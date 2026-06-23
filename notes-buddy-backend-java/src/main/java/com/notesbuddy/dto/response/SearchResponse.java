package com.notesbuddy.dto.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class SearchResponse<T> {
    private List<T> data;
    private Meta meta;

    @Getter
    @Setter
    @AllArgsConstructor
    public static class Meta {
        private long total;
        private int page;
        private int limit;
        private int lastPage;
    }
}
