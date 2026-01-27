package com.example.telegram;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class RequestStore {
    private final AtomicLong counter = new AtomicLong(1);
    private final Map<Long, RequestEntry> requests = new ConcurrentHashMap<>();

    public RequestEntry create(long chatId, String customerName, String phoneNumber, Tariff tariff) {
        long id = counter.getAndIncrement();
        RequestEntry entry = new RequestEntry(
            id,
            chatId,
            customerName,
            phoneNumber,
            tariff.getName(),
            tariff.getPrice()
        );
        requests.put(id, entry);
        return entry;
    }

    public Optional<RequestEntry> findById(long id) {
        return Optional.ofNullable(requests.get(id));
    }

    public List<RequestEntry> listAll() {
        List<RequestEntry> result = new ArrayList<>(requests.values());
        result.sort(Comparator.comparing(RequestEntry::getCreatedAt).reversed());
        return result;
    }

    public long count() {
        return requests.size();
    }
}
