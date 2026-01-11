package org.local.edi.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.local.edi.dto.ProductImportDto;
import org.local.edi.entity.Product;
import org.local.edi.mapper.ProductMapper;
import org.local.edi.repository.ProductRepository;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import org.hibernate.StatelessSession;
import org.hibernate.Transaction;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {


    @PersistenceContext
    private EntityManager entityManager;

    private static final int DEFAULT_BATCH_SIZE = 2000; // tuned for Hibernate batching

    /**
     * Default import uses the parallel stateless path (multi-threaded).
     */
    public DataImportResultDto importCsv(MultipartFile file) {
        int threads = Math.max(1, Runtime.getRuntime().availableProcessors() - 1);
        return importCsvParallelStateless(file, DEFAULT_BATCH_SIZE, threads);
    }

    /**
     * Parallel bulk insert using multiple StatelessSession workers.
     * - Parses CSV into memory (list of CSVRecord)
     * - Uses a shared index for workers to fetch next record
     * - Each worker opens its own StatelessSession and inserts in batches
     */
    public DataImportResultDto importCsvParallelStateless(MultipartFile file, int batchSize, int threads) {
        if (file == null || file.isEmpty()) {
            return DataImportResultDto.builder()
                    .totalRows(0)
                    .importedRows(0)
                    .failedRows(0)
                    .errors(List.of("Uploaded file is empty"))
                    .build();
        }

        long start = System.currentTimeMillis();
        List<String> errorsList = new CopyOnWriteArrayList<>();
        Queue<CSVRecord> recordsQueue = new ConcurrentLinkedQueue<>();
        AtomicInteger totalRows = new AtomicInteger(0);

        // parse CSV into list
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
             CSVParser csvParser = CSVFormat.DEFAULT
                     .builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setTrim(true)
                     .setDelimiter(';')
                     .build()
                     .parse(reader)) {

            List<CSVRecord> records = csvParser.getRecords();
            totalRows.set(records.size());
            recordsQueue.addAll(records);
            log.info("Parsed {} CSV records, starting parallel import with {} threads and batchSize={}", records.size(), threads, batchSize);
        } catch (Exception e) {
            log.error("Error parsing CSV for parallel import", e);
            return DataImportResultDto.builder()
                    .totalRows(0)
                    .importedRows(0)
                    .failedRows(0)
                    .errors(List.of("CSV parse error: " + e.getMessage()))
                    .build();
        }

        // shared counters
        AtomicLong sequence = new AtomicLong(1L); // sequential numero across threads
        AtomicInteger imported = new AtomicInteger(0);
        AtomicInteger skipped = new AtomicInteger(0);
        AtomicInteger failed = new AtomicInteger(0);

        // get SessionFactory once
        org.hibernate.SessionFactory sessionFactory = entityManager.unwrap(org.hibernate.Session.class).getSessionFactory();

        ExecutorService exec = Executors.newFixedThreadPool(threads);
        AtomicInteger activeWorkers = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(threads);

        for (int t = 0; t < threads; t++) {
            exec.submit(() -> {
                activeWorkers.incrementAndGet();
                Transaction tx = null;
                int localBatch = 0;
                try (StatelessSession session = sessionFactory.openStatelessSession()) {
                    tx = session.beginTransaction();

                    while (true) {
                        CSVRecord record = recordsQueue.poll();
                        if (record == null) break;

                        try {
                            ProductImportDto dto = ProductMapper.fromCsvRecord(record);
                            if (dto.getCodePrd() == null && dto.getPo1() == null && dto.getCin() == null) {
                                skipped.incrementAndGet();
                                if (errorsList.size() < 500)
                                    errorsList.add("Row " + record.getRecordNumber() + ": missing identifier fields");
                                continue;
                            }

                            Product entity = ProductMapper.toEntity(dto);
                            entity.setNumero(sequence.getAndIncrement());

                            session.insert(entity);
                            localBatch++;

                            if (localBatch >= batchSize) {
                                tx.commit();
                                imported.addAndGet(localBatch);
                                localBatch = 0;
                                tx = session.beginTransaction();
                            }

                        } catch (Exception ex) {
                            failed.incrementAndGet();
                            if (errorsList.size() < 500)
                                errorsList.add("Row " + record.getRecordNumber() + ": " + ex.getMessage());
                        }
                    }

                    if (localBatch > 0 && tx != null) {
                        tx.commit();
                        imported.addAndGet(localBatch);
                    }

                } catch (Exception e) {
                    log.error("Worker encountered an error", e);
                    if (tx != null) {
                        try {
                            tx.rollback();
                        } catch (Exception ex) { /* ignore */ }
                    }
                    errorsList.add("Worker fatal: " + e.getMessage());
                } finally {
                    activeWorkers.decrementAndGet();
                    latch.countDown();
                }
            });
        }

        exec.shutdown();
        try {
            // wait for workers (with generous timeout)
            boolean finished = latch.await(30, TimeUnit.MINUTES);
            if (!finished) {
                log.warn("Parallel import did not finish in time");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Parallel import interrupted", e);
        }

        long elapsed = System.currentTimeMillis() - start;
        int importedRows = imported.get();
        int failedRows = failed.get();
        int skippedRows = skipped.get();
        log.info("Parallel stateless import finished: total={} imported={} skipped={} failed={} elapsedMs={}", totalRows.get(), importedRows, skippedRows, failedRows, elapsed);

        return DataImportResultDto.builder()
                .totalRows(totalRows.get())
                .importedRows(importedRows)
                .failedRows(failedRows + skippedRows)
                .errors(new ArrayList<>(errorsList))
                .build();
    }


}
