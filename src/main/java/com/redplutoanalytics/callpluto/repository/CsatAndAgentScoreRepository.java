package com.redplutoanalytics.callpluto.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.redplutoanalytics.callpluto.model.RecordingLvlAiOutput;

@Repository
public interface CsatAndAgentScoreRepository extends JpaRepository<RecordingLvlAiOutput, Long> {
}