package com.aluracursos.forohub.api.repository;

import com.aluracursos.forohub.api.model.Topic;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TopicRepository extends JpaRepository<Topic, Long> {
    boolean existsByTitleAndContent(String title, String content);

    boolean existsByTitleAndContentAndIdNot(String title, String content, Long id);
}
