package com.internship.tool.service;

import com.internship.tool.entity.AuditIssue;
import com.internship.tool.exception.ResourceNotFoundException;
import com.internship.tool.repository.AuditIssueRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditIssueServiceTest {

    @Mock AuditIssueRepository issueRepository;
    @Mock AiServiceClient       aiServiceClient;

    @InjectMocks AuditIssueService service;

    private AuditIssue sampleIssue() {
        return AuditIssue.builder()
                .id(1L)
                .title("Test Issue")
                .department("Finance")
                .status("Open")
                .severity("High")
                .raisedDate(LocalDate.now().minusDays(5))
                .deleted(false)
                .build();
    }

    // ── Test 1: findById returns issue ────────────────────────────
    @Test
    void findById_returnsIssue() {
        AuditIssue issue = sampleIssue();
        when(issueRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(issue));

        AuditIssue result = service.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Test Issue");
    }

    // ── Test 2: findById throws when not found ────────────────────
    @Test
    void findById_throwsWhenNotFound() {
        when(issueRepository.findByIdAndDeletedFalse(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ── Test 3: create saves and returns issue ────────────────────
    @Test
    void create_savesAndReturnsIssue() {
        AuditIssue issue = sampleIssue();
        issue.setId(null);
        when(issueRepository.save(any())).thenReturn(sampleIssue());

        AuditIssue result = service.create(issue);

        assertThat(result).isNotNull();
        verify(issueRepository, times(1)).save(any());
    }

    // ── Test 4: create throws on blank title ──────────────────────
    @Test
    void create_throwsOnBlankTitle() {
        AuditIssue issue = sampleIssue();
        issue.setTitle("");

        assertThatThrownBy(() -> service.create(issue))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Title");
    }

    // ── Test 5: create throws on blank department ─────────────────
    @Test
    void create_throwsOnBlankDepartment() {
        AuditIssue issue = sampleIssue();
        issue.setDepartment("  ");

        assertThatThrownBy(() -> service.create(issue))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Department");
    }

    // ── Test 6: update patches title ──────────────────────────────
    @Test
    void update_patchesTitle() {
        AuditIssue existing = sampleIssue();
        AuditIssue patch    = AuditIssue.builder().title("Updated Title").build();
        when(issueRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(existing));
        when(issueRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AuditIssue result = service.update(1L, patch);

        assertThat(result.getTitle()).isEqualTo("Updated Title");
    }

    // ── Test 7: update sets closedDate when status=Closed ─────────
    @Test
    void update_setsClosedDateOnClose() {
        AuditIssue existing = sampleIssue();
        AuditIssue patch    = AuditIssue.builder().status("Closed").build();
        when(issueRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(existing));
        when(issueRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AuditIssue result = service.update(1L, patch);

        assertThat(result.getClosedDate()).isEqualTo(LocalDate.now());
    }

    // ── Test 8: softDelete marks deleted=true ─────────────────────
    @Test
    void softDelete_marksDeleted() {
        AuditIssue issue = sampleIssue();
        when(issueRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(issue));
        when(issueRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.softDelete(1L);

        verify(issueRepository).save(argThat(i -> Boolean.TRUE.equals(i.getDeleted())));
    }

    // ── Test 9: getStats returns correct keys ─────────────────────
    @Test
    void getStats_returnsExpectedKeys() {
        when(issueRepository.countByDeletedFalse()).thenReturn(30L);
        when(issueRepository.countByStatusAndDeletedFalse(anyString())).thenReturn(5L);
        when(issueRepository.countBySeverityAndDeletedFalse(anyString())).thenReturn(2L);
        when(issueRepository.findOverdueIssues(any())).thenReturn(List.of());
        when(issueRepository.avgResolutionDays()).thenReturn(14.5);

        var stats = service.getStats();

        assertThat(stats).containsKeys("total","open","inProgress","resolved","closed",
                "critical","high","overdue","avgResolutionDays");
        assertThat(stats.get("total")).isEqualTo(30L);
    }

    // ── Test 10: findAll returns paginated result ─────────────────
    @Test
    void findAll_returnsPaginatedResult() {
        AuditIssue issue = sampleIssue();
        Page<AuditIssue> page = new PageImpl<>(List.of(issue));
        Pageable pageable = PageRequest.of(0, 10);
        when(issueRepository.findByDeletedFalse(pageable)).thenReturn(page);

        Page<AuditIssue> result = service.findAll(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("Test Issue");
    }
}
