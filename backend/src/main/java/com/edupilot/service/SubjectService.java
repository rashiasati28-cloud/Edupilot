package com.edupilot.service;

import com.edupilot.dto.SubjectDTO;
import com.edupilot.dto.SubjectRequest;
import com.edupilot.mapper.SubjectMapper;
import com.edupilot.repository.SubjectRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubjectService {
  private final SubjectRepository subjectRepository;

  public SubjectService(SubjectRepository subjectRepository) {
    this.subjectRepository = subjectRepository;
  }

  @Transactional(readOnly = true)
  public List<SubjectDTO> listAll() {
    return subjectRepository.findAll().stream().map(SubjectMapper::toDto).toList();
  }

  @Transactional
  public SubjectDTO create(SubjectRequest request) {
    return SubjectMapper.toDto(subjectRepository.save(SubjectMapper.toEntity(request)));
  }
}
