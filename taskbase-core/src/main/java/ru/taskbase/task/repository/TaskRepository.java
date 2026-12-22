package ru.taskbase.task.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.taskbase.task.Task;

import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Task t where t.id = :id")
    Optional<Task> findForUpdate(@Param("id") long id);

    Page<Task> findAllByFavoriteTrue(Pageable pageable);

    @Query("""
        select t from Task t
        where (:q = '' or locate(lower(:q), lower(t.description)) > 0)
          and (:themeId is null or t.theme.id = :themeId)
          and (:kimNumber is null or :kimNumber between t.kimFrom and t.kimTo)
          and (:source = '' or locate(lower(:source), lower(t.source)) > 0)
          and (:favorite is null or t.favorite = :favorite)
          and (:used is null or t.used = :used)
        """)
    Page<Task> searchTasks(@Param("q") String q,
                           @Param("themeId") Long themeId,
                           @Param("kimNumber") Integer kimNumber,
                           @Param("source") String source,
                           @Param("favorite") Boolean favorite,
                           @Param("used") Boolean used,
                           Pageable pageable);

    @Query("""
            select distinct t.source from Task t
            where t.source is not null and trim(t.source) <> ''
            order by t.source
            """)
    List<String> findSources();
}
