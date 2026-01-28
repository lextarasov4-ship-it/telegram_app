package com.example.telegram;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UserStateStore {
    private final Map<Long, UserState> states = new ConcurrentHashMap<>();

    public UserState get(long chatId) {
        return states.computeIfAbsent(chatId, id -> new UserState());
    }

    public void reset(long chatId) {
        UserState state = get(chatId);
        state.reset();
    }
}
