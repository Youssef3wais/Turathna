package com.turathna.publishing.service;

import org.springframework.data.domain.Page;

import com.turathna.publishing.dto.submission.CreateSubmissionDto;
import com.turathna.publishing.dto.submission.SubmissionResponse;

public interface ISubmissionService {

    /** Creates a pending story submission for the specified author. */
    SubmissionResponse create(Integer authorId, CreateSubmissionDto dto);

    /** Lists the specified author's submissions. */
    Page<SubmissionResponse> getMySubmissions(
            Integer authorId, int page, int size);

    /** Returns one submission belonging to the specified author. */
    SubmissionResponse getMySubmission(Integer authorId, Integer id);
}
