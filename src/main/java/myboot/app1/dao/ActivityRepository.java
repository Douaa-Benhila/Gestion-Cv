package myboot.app1.dao;

import myboot.app1.model.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ActivityRepository extends JpaRepository<Activity,Long> {
  Page<Activity> findByPersonId(Long personId, Pageable pageable);
}
