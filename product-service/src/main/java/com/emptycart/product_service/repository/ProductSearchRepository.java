package com.emptycart.product_service.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class ProductSearchRepository {

    private static final int MAX_WORD = 5;
    private static final int MAX_WORD_LENGTH = 50;

    @PersistenceContext
    private EntityManager  em;

    public record  Result(List<Long> ids, long total){}

    public Result search(String text, Long categoryId, String categoryPath, int page, int size)
    {
        StringBuilder from = new StringBuilder(
                " From products p JOIN categories c ON c.id = p.category_id"
                +" where p.status = 'active'"
                +" AND EXISTS (select 1 FROM vendor_products vp"
                +" WHERE vp.product_id = p.id And vp.active = true)"
            );
        Map<String, Object> params = new HashMap<String, Object>();

        if(categoryId != null)
        {
            from.append(" AND (c.id = :catId OR c.path LIKE :catPath)");
            params.put("catId", categoryId);
            params.put("catPath", categoryPath + "%");
        }

        List<String> words = words(text);
        for(int i=0; i<words.size(); i++)
        {
            String k = "k" + i;
            from.append(" AND (LOWER(p.name) LIKE :").append(k).append(" ESCAPE '!'")
                    .append(" OR LOWER(p.description) LIKE :").append(k).append(" ESCAPE '!'")
                    .append(" OR LOWER(p.brand) LIKE :").append(k).append(" ESCAPE '!'")
                    .append(" OR LOWER(c.name) LIKE :").append(k).append(" ESCAPE '!')");
            params.put(k,"%" + escape(words.get(i)) + "%");
        }

        Query idQuery = em.createNativeQuery(" SELECT p.id " + from + " ORDER BY p.name, p.id");
        Query countQuery = em.createNativeQuery(" SELECT COUNT(*) " + from);
        params.forEach((name, value) -> {
        idQuery.setParameter(name, value);
        countQuery.setParameter(name, value);
    });

        idQuery.setFirstResult(page * size);
        idQuery.setMaxResults(size);

        List<?> rows = idQuery.getResultList();
        List<Long> ids = rows.stream()
                .map(r ->((Number)r).longValue()).toList();
        long total = ((Number) countQuery.getSingleResult()).longValue();
        return new Result(ids, total);
    }

    private static List<String> words(String text) {
        if(text==null || text.isBlank())
        {
            return List.of();
        }
        return Arrays.stream(text.trim().toLowerCase().split("\\s+"))
                .map(w -> w.length() > MAX_WORD_LENGTH ? w.substring(0,MAX_WORD_LENGTH) : w)
                .limit(MAX_WORD)
                .toList();
    }

    private static String escape(String word) {
        return word.replace("!","!!").replace("%","!%").replace("_","!_");
    }

}
