package com.turathna.publishing.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.turathna.publishing.dto.submission.SubmissionResponse;
import com.turathna.publishing.exception.InvalidSubmissionStateException;
import com.turathna.publishing.mapper.SubmissionMapper;
import com.turathna.publishing.model.PostSubmission;
import com.turathna.publishing.model.SubmissionStatus;
import com.turathna.publishing.repository.SubmissionRepository;
import com.turathna.publishing.service.IOutboxEventService;
import com.turathna.publishing.service.impl.ModerationService;

@ExtendWith(MockitoExtension.class)
class ModerationServiceTest {

    @Mock
    private SubmissionRepository submissionRepository;

    @Mock
    private SubmissionMapper submissionMapper;

    @Mock
    private IOutboxEventService outboxEventService;

    private ModerationService moderationService;

    @BeforeEach
    void setUp() {
        moderationService = new ModerationService(
                submissionRepository, submissionMapper, outboxEventService);
    }

    @Test
    void approveMarksSubmissionAndEnqueuesEvent() {
        PostSubmission submission = pendingSubmission();
        SubmissionResponse response = new SubmissionResponse();
        when(submissionRepository.findById(7)).thenReturn(Optional.of(submission));
        when(submissionRepository.save(submission)).thenReturn(submission);
        when(submissionMapper.toResponse(submission)).thenReturn(response);

        SubmissionResponse result =
                moderationService.approve(7, 42, "Reviewed");

        assertSame(response, result);
        assertEquals(SubmissionStatus.APPROVED, submission.getStatus());
        assertEquals(42, submission.getReviewerId());
        assertEquals("Reviewed", submission.getReviewNote());
        verify(outboxEventService).enqueueApprovedEvent(submission);
    }

    @Test
    void alreadyReviewedSubmissionCannotBeApprovedAgain() {
        PostSubmission submission = pendingSubmission();
        submission.setStatus(SubmissionStatus.REJECTED);
        when(submissionRepository.findById(7)).thenReturn(Optional.of(submission));

        assertThrows(
                InvalidSubmissionStateException.class,
                () -> moderationService.approve(7, 42, null));
    }

    private PostSubmission pendingSubmission() {
        PostSubmission submission = new PostSubmission();
        submission.setId(7);
        submission.setStatus(SubmissionStatus.PENDING);
        return submission;
    }
}
