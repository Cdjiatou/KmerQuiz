package org.com.camerquiz.services;

import org.com.camerquiz.dto.request.GainRequestDTO;
import org.com.camerquiz.dto.response.GainResponseDTO;
import org.com.camerquiz.entities.Gain;
import org.com.camerquiz.mappers.GainMapper;
import org.com.camerquiz.repositories.GainRepository;
import org.com.camerquiz.services.Implementation.GainService;
import org.com.camerquiz.services.exception.DuplicatedRessourceException;
import org.com.camerquiz.services.exception.RessourceException;
import org.com.camerquiz.utils.TypeGain;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GainServiceTest {

    @Mock
    GainRepository gainRepository;
    @Mock
    GainMapper gainMapper;

    @InjectMocks
    GainService gainService;

    @Test
    @DisplayName("save : enregistre un gain ou lève DuplicatedRessourceException")
    void save_shouldSaveOrThrow() {
        GainRequestDTO req = new GainRequestDTO("G1", "Bonus 5000", TypeGain.MONEY, 80.0);
        Gain entity = new Gain();
        entity.setIdGain("G1");
        entity.setNomGain("Bonus 5000");
        GainResponseDTO dto = new GainResponseDTO("G1", "Bonus 5000", TypeGain.MONEY, 80.0);

        when(gainRepository.existsById("G1")).thenReturn(false);
        when(gainRepository.findAll()).thenReturn(List.of());
        when(gainMapper.toEntity(req)).thenReturn(entity);
        when(gainRepository.save(entity)).thenReturn(entity);
        when(gainMapper.toDTO(entity)).thenReturn(dto);

        assertThat(gainService.save(req)).isEqualTo(dto);

        when(gainRepository.existsById("G1")).thenReturn(true);
        assertThatThrownBy(() -> gainService.save(req)).isInstanceOf(DuplicatedRessourceException.class);
    }

    @Test
    @DisplayName("getGainById, update, findAll, findByNom et delete")
    void crudOperations_shouldWork() {
        Gain g = new Gain();
        g.setIdGain("G1");
        g.setNomGain("Bonus 5000");
        GainResponseDTO dto = new GainResponseDTO("G1", "Bonus 5000", TypeGain.MONEY, 80.0);

        when(gainRepository.findById("G1")).thenReturn(Optional.of(g));
        when(gainMapper.toDTO(g)).thenReturn(dto);
        assertThat(gainService.getGainById("G1")).isEqualTo(dto);

        when(gainRepository.findAll()).thenReturn(List.of(g));
        when(gainRepository.save(g)).thenReturn(g);
        assertThat(gainService.update("G1", new GainRequestDTO("G1", "Bonus 5000", TypeGain.MONEY, 90.0))).isEqualTo(dto);

        when(gainMapper.toDTOList(List.of(g))).thenReturn(List.of(dto));
        assertThat(gainService.findAll()).containsExactly(dto);
        assertThat(gainService.findByNom("bonus")).containsExactly(dto);

        when(gainRepository.existsById("G1")).thenReturn(true);
        gainService.delete("G1");
        verify(gainRepository).deleteById("G1");

        when(gainRepository.existsById("NOPE")).thenReturn(false);
        assertThatThrownBy(() -> gainService.delete("NOPE")).isInstanceOf(RessourceException.class);
    }
}
