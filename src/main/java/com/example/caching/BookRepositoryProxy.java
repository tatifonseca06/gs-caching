package com.example.caching;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Proxy Pattern implementation for BookRepository.
 *
 * This proxy controls access to the real SimpleBookRepository,
 * adding caching behavior transparently to the client.
 * The client (BookController/AppRunner) only knows about the BookRepository interface.
 */
@Primary
@Component
public class BookRepositoryProxy implements BookRepository {

    private static final Logger logger = LoggerFactory.getLogger(BookRepositoryProxy.class);

    // The real subject — the actual slow repository
    private final SimpleBookRepository realRepository;

    // The cache maintained by the proxy
    private final Map<String, Book> cache = new HashMap<>();

    public BookRepositoryProxy(SimpleBookRepository realRepository) {
        this.realRepository = realRepository;
    }

    @Override
    public Book getByIsbn(String isbn) {
        if (cache.containsKey(isbn)) {
            logger.info("[PROXY] Cache HIT for isbn: {}", isbn);
            return cache.get(isbn);
        }

        logger.info("[PROXY] Cache MISS for isbn: {} — delegating to real repository", isbn);
        Book book = realRepository.getByIsbn(isbn);
        cache.put(isbn, book);
        return book;
    }

    public void clearCache() {
        logger.info("[PROXY] Clearing cache ({} entries)", cache.size());
        cache.clear();
    }

    public int getCacheSize() {
        return cache.size();
    }

    public boolean isCached(String isbn) {
        return cache.containsKey(isbn);
    }
}
