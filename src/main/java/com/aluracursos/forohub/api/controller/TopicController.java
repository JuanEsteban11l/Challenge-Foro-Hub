package com.aluracursos.forohub.api.controller;

import com.aluracursos.forohub.api.dto.TopicRequest;
import com.aluracursos.forohub.api.model.Topic;
import com.aluracursos.forohub.api.model.exception.ValidarNoDuplicadoTopicoException;
import com.aluracursos.forohub.api.repository.TopicRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/topics")
public class TopicController {

    private final TopicRepository topicRepository;

    public TopicController(TopicRepository topicRepository) {
        this.topicRepository = topicRepository;
    }

    @PostMapping
    public ResponseEntity<Topic> createTopic(@RequestBody @Valid TopicRequest datos) {
        if (topicRepository.existsByTitleAndContent(datos.title(), datos.content())) {
            throw new ValidarNoDuplicadoTopicoException("Ya existe un tópico con ese título y contenido");
        }
        Topic topic = topicRepository.save(new Topic(null, datos.title(), datos.content()));
        return ResponseEntity.created(URI.create("/api/topics/" + topic.getId())).body(topic);
    }

    @GetMapping
    public List<Topic> getAllTopics() {
        return topicRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Topic> getTopicById(@PathVariable Long id) {
        return topicRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Topic> updateTopic(@PathVariable Long id, @RequestBody @Valid TopicRequest datos) {
        return topicRepository.findById(id).map(topic -> {
            if (topicRepository.existsByTitleAndContentAndIdNot(datos.title(), datos.content(), id)) {
                throw new ValidarNoDuplicadoTopicoException("Ya existe otro tópico con ese título y contenido");
            }
            topic.setTitle(datos.title());
            topic.setContent(datos.content());
            return ResponseEntity.ok(topicRepository.save(topic));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTopic(@PathVariable Long id) {
        if (!topicRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        topicRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
