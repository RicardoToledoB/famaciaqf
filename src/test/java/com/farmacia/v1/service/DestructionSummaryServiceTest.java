package com.farmacia.v1.service;

import com.farmacia.v1.dto.DestructionSummaryDTO.Request;
import com.farmacia.v1.entity.DestructionSummaryEntity;
import com.farmacia.v1.repository.*;
import com.farmacia.v1.service.impl.DestructionSummaryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DestructionSummaryServiceTest {
    DestructionSummaryRepository summaries;
    DestructionSummaryItemRepository items;
    UserRepository users;
    MethodDestructionRepository methods;
    JdbcTemplate jdbc;
    DestructionSummaryServiceImpl service;
    @BeforeEach void setup() {
        summaries=mock(DestructionSummaryRepository.class); items=mock(DestructionSummaryItemRepository.class);
        users=mock(UserRepository.class); methods=mock(MethodDestructionRepository.class); jdbc=mock(JdbcTemplate.class);
        service=new DestructionSummaryServiceImpl(summaries,items,users,methods,jdbc);
    }
    Request request(List<Integer> ids) { return new Request("TEST-001",LocalDate.of(2026,12,3),null,1,ids); }
    @Test void rejectsDuplicateHeaderBeforeWrites() {
        var e=assertThrows(ResponseStatusException.class,()->service.create(request(List.of(1,1)),"test@example.invalid"));
        assertEquals(HttpStatus.BAD_REQUEST,e.getStatusCode()); verifyNoInteractions(summaries,items,users,methods,jdbc);
    }
    @Test void rejectsEmptyHeaderList() {
        var e=assertThrows(ResponseStatusException.class,()->service.create(request(List.of()),"test@example.invalid"));
        assertEquals(HttpStatus.BAD_REQUEST,e.getStatusCode()); verifyNoInteractions(summaries,items,users,methods,jdbc);
    }
    @Test void rejectsDuplicateNumber() {
        when(summaries.existsByActNumber("TEST-001")).thenReturn(true);
        var e=assertThrows(ResponseStatusException.class,()->service.create(request(List.of(1)),"test@example.invalid"));
        assertEquals(HttpStatus.CONFLICT,e.getStatusCode()); verifyNoInteractions(items,users,methods,jdbc);
    }
    @Test void rejectsEditingIssuedSummary() {
        var s=new DestructionSummaryEntity(); s.setId(1L); s.setState("EMITIDA");
        when(summaries.lockActive(1L)).thenReturn(Optional.of(s));
        var e=assertThrows(ResponseStatusException.class,()->service.update(1L,request(List.of(1))));
        assertEquals(HttpStatus.CONFLICT,e.getStatusCode()); verifyNoInteractions(items,users,methods,jdbc);
    }
    @Test void rejectsEmissionWithoutMethod() {
        var s=new DestructionSummaryEntity(); s.setId(1L); s.setState("BORRADOR");
        when(summaries.lockActive(1L)).thenReturn(Optional.of(s));
        var e=assertThrows(ResponseStatusException.class,()->service.emit(1L));
        assertEquals(HttpStatus.BAD_REQUEST,e.getStatusCode()); verifyNoInteractions(items,users,methods,jdbc);
    }
    @Test void rejectsUnknownState() {
        var e=assertThrows(ResponseStatusException.class,()->service.list(null,"OTRO",PageRequest.of(0,20)));
        assertEquals(HttpStatus.BAD_REQUEST,e.getStatusCode()); verifyNoInteractions(summaries,items,users,methods,jdbc);
    }
    @Test void rejectsMissingSummary() {
        when(summaries.findByIdAndDeletedAtIsNull(99L)).thenReturn(Optional.empty());
        var e=assertThrows(ResponseStatusException.class,()->service.get(99L));
        assertEquals(HttpStatus.NOT_FOUND,e.getStatusCode());
    }
}
