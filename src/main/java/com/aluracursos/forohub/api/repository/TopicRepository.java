package com.aluracursos.forohub.api.repository;


import com.aluracursos.foro_hub.api.model.Topic;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TopicRepository extends JpaRepository<Topic, Long> {

}
