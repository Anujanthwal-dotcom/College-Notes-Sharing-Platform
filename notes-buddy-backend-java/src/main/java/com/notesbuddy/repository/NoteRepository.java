package com.notesbuddy.repository;

import com.notesbuddy.entity.Note;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NoteRepository extends JpaRepository<Note, Long>, JpaSpecificationExecutor<Note> {

    @Query("SELECT n FROM Note n LEFT JOIN FETCH n.college LEFT JOIN FETCH n.course WHERE n.user.id = :userId")
    List<Note> findByUserIdWithDetails(@Param("userId") Long userId);

    @Query("SELECT n FROM Note n LEFT JOIN FETCH n.college LEFT JOIN FETCH n.course LEFT JOIN FETCH n.user " +
           "WHERE n.college.collegeName = :collegeName AND n.user.id <> :userId ORDER BY n.createdAt DESC")
    List<Note> findByCollegeNameExcludingUser(@Param("collegeName") String collegeName,
                                               @Param("userId") Long userId);
}
