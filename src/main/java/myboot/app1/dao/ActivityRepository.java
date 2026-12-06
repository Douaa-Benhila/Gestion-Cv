package myboot.app1.dao;

import myboot.app1.model.Activity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityRepository extends JpaRepository<Activity,Long> {
  List<Activity> findByPersonId(Long personId);
}
