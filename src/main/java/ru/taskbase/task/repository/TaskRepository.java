package ru.taskbase.task.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.taskbase.task.Task;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    Page<Task> findByDescriptionContainingIgnoreCase(String query, Pageable pageable);

    Page<Task> findByTheme_Id(Long themeId, Pageable pageable);

    Page<Task> findByTheme_IdAndDescriptionContainingIgnoreCase(Long themeId, String query, Pageable pageable);

    List<Task> findAllByKimFromIsNullAndKimToIsNull();

    Page<Task> findAllByFavoriteTrue(Pageable pageable);

    @Query("""
        select t from Task t
        where (:q = '' or locate(lower(:q), lower(t.description)) > 0)
          and (:themeId is null or t.theme.id = :themeId)
          and (:kimNumber is null or :kimNumber between t.kimFrom and t.kimTo)
          and (:source is null or t.source =:source)
          and (:favorite is null or t.favorite =:favorite)
        """)
    Page<Task> searchTasks(@Param("q") String q,
                           @Param("themeId") Long themeId,
                           @Param("kimNumber") Integer kimNumber,
                           @Param("source") String source,
                           @Param("favorite") Boolean favorite,
                           Pageable pageable);

    @Query("""
            select distinct t.source from Task t
            where t.source is not null and trim(t.source) <> ''
            order by t.source
            """)
    List<String> findSources();
}
