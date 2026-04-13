package com.example.caching;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "*")
public class BookController {

    private final BookRepositoryProxy bookRepositoryProxy;

    public BookController(BookRepositoryProxy bookRepositoryProxy) {
        this.bookRepositoryProxy = bookRepositoryProxy;
    }

    /**
     * Fetch a book by ISBN.
     * The proxy handles caching transparently — the controller doesn't know about it.
     */
    @GetMapping("/{isbn}")
    public ResponseEntity<Map<String, Object>> getBook(@PathVariable String isbn) {
        long start = System.currentTimeMillis();

        boolean wasCached = bookRepositoryProxy.isCached(isbn);
        Book book = bookRepositoryProxy.getByIsbn(isbn);

        long elapsed = System.currentTimeMillis() - start;

        return ResponseEntity.ok(Map.of(
            "book", Map.of("isbn", book.getIsbn(), "title", book.getTitle()),
            "fromCache", wasCached,
            "elapsedMs", elapsed,
            "cacheSize", bookRepositoryProxy.getCacheSize()
        ));
    }

    /**
     * Clear the proxy cache.
     */
    @DeleteMapping("/cache")
    public ResponseEntity<Map<String, String>> clearCache() {
        bookRepositoryProxy.clearCache();
        return ResponseEntity.ok(Map.of("message", "Cache cleared successfully"));
    }

    /**
     * Get cache status.
     */
    @GetMapping("/cache/status")
    public ResponseEntity<Map<String, Object>> cacheStatus() {
        return ResponseEntity.ok(Map.of(
            "cacheSize", bookRepositoryProxy.getCacheSize(),
            "message", bookRepositoryProxy.getCacheSize() > 0
                ? bookRepositoryProxy.getCacheSize() + " book(s) in cache"
                : "Cache is empty"
        ));
    }
}
