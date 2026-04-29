package com.zerovault.repository;

import com.zerovault.model.AppUser;
import com.zerovault.model.KeywordIndex;
import com.zerovault.model.StoredFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface KeywordIndexRepository extends JpaRepository<KeywordIndex, Long> {

    void deleteByFile(StoredFile file);

    @Query("""
        select k.file.id as fileId, sum(k.frequency) as score
        from KeywordIndex k
        where k.user = :user and k.keywordHash in :keywordHashes
        group by k.file.id
        order by score desc
        """)
    List<SearchScoreRow> findRankedFileIds(
        @Param("user") AppUser user,
        @Param("keywordHashes") List<String> keywordHashes
    );

    interface SearchScoreRow {
        Long getFileId();

        Long getScore();
    }
}
