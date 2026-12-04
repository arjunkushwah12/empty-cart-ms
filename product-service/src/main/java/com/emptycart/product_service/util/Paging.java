package com.emptycart.product_service.util;

import com.emptycart.platform.commons.model.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

public final class Paging {

    private Paging() {}

    public static int page(int page){
        return Math.max(page, 0);
    }
    public static int size(int size){
        return Math.min(Math.max(size, 1), 100);
    }
    public static Pageable of(int page, int size){
        return PageRequest.of(page(page), size(size), Sort.by(Sort.Direction.ASC, "id"));
    }

    public static <T>PageResponse<T> response(Page<?> p, List<T> item){
        return new PageResponse<>(item, p.getNumber(),p.getSize(),p.getTotalElements(),p.getTotalPages());
    }
}
