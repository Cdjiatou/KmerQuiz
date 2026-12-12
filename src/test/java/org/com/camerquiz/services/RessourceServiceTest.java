package org.com.camerquiz.services;

import org.com.camerquiz.dto.request.RessourceRequestDTO;
import org.com.camerquiz.dto.response.RessourceResponseDTO;
import org.com.camerquiz.entities.Gain;
import org.com.camerquiz.entities.Question;
import org.com.camerquiz.entities.Ressource;
import org.com.camerquiz.mappers.RessourceMapper;
import org.com.camerquiz.repositories.GainRepository;
import org.com.camerquiz.repositories.QuestionParty;
import org.com.camerquiz.repositories.RessourceRepository;
import org.com.camerquiz.services.Implementation.RessourceService;
import org.com.camerquiz.services.exception.RessourceException;
import org.com.camerquiz.utils.TypeRessource;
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
class RessourceServiceTest {

    @Mock
    RessourceRepository ressourceRepository;
    @Mock
    RessourceMapper ressourceMapper;
    @Mock
    QuestionParty questionRepository;
    @Mock
    GainRepository gainRepository;

    @InjectMocks
    RessourceService ressourceService;

    @Test
    @DisplayName("createRessource : rattache question et gain et sauvegarde")
    void createRessource_shouldSave() {
        RessourceRequestDTO req = new RessourceRequestDTO("Img", "Desc", "http://img.png", TypeRessource.IMAGE, 1L, "G1");
        Ressource r = new Ressource();
        Question q = new Question();
        Gain g = new Gain();
        RessourceResponseDTO dto = new RessourceResponseDTO(1L, "Img", "Desc", "http://img.png", TypeRessource.IMAGE, 1L, "G1");

        when(ressourceMapper.toEntity(req)).thenReturn(r);
        when(questionRepository.findById(1L)).thenReturn(Optional.of(q));
        when(gainRepository.findById("G1")).thenReturn(Optional.of(g));
        when(ressourceRepository.save(r)).thenReturn(r);
        when(ressourceMapper.toDTO(r)).thenReturn(dto);

        assertThat(ressourceService.createRessource(req)).isEqualTo(dto);
    }

    @Test
    @DisplayName("getRessourceById, updateRessource, findAll, deleteRessource")
    void crudOperations_shouldWork() {
        Ressource r = new Ressource();
        r.setIdRessource(1L);
        RessourceRequestDTO req = new RessourceRequestDTO("Img", "Desc", "http://img.png", TypeRessource.IMAGE, 1L, "G1");
        RessourceResponseDTO dto = new RessourceResponseDTO(1L, "Img", "Desc", "http://img.png", TypeRessource.IMAGE, 1L, "G1");

        when(ressourceRepository.findById(1L)).thenReturn(Optional.of(r));
        when(ressourceMapper.toDTO(r)).thenReturn(dto);
        assertThat(ressourceService.getRessourceById(1L)).isEqualTo(dto);

        when(questionRepository.findById(1L)).thenReturn(Optional.of(new Question()));
        when(gainRepository.findById("G1")).thenReturn(Optional.of(new Gain()));
        when(ressourceRepository.save(r)).thenReturn(r);
        assertThat(ressourceService.updateRessource(1L, req)).isEqualTo(dto);

        when(ressourceRepository.findAll()).thenReturn(List.of(r));
        when(ressourceMapper.toDTOList(List.of(r))).thenReturn(List.of(dto));
        assertThat(ressourceService.findAll()).containsExactly(dto);

        when(ressourceRepository.existsById(1L)).thenReturn(true);
        ressourceService.deleteRessource(1L);
        verify(ressourceRepository).deleteById(1L);

        when(ressourceRepository.existsById(99L)).thenReturn(false);
        assertThatThrownBy(() -> ressourceService.deleteRessource(99L)).isInstanceOf(RessourceException.class);
    }
}
