package com.ansh.student_database.repository;

import com.ansh.student_database.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    List<Announcement> findByOrderByCreatedDateDesc();
    
    @Query("SELECT a FROM Announcement a WHERE a.department IS NULL OR a.department.id = :departmentId ORDER BY a.createdDate DESC")
    List<Announcement> findGlobalAndByDepartmentId(Long departmentId);
}

