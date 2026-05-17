
package com.clinic.repository;

import com.clinic.entity.QueueEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QueueRepository extends JpaRepository<QueueEntry, Long> {
}
