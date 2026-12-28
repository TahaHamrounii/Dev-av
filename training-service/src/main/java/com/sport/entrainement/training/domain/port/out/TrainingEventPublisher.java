package com.sport.entrainement.training.domain.port.out;

import com.sport.entrainement.training.domain.event.SeanceTermineeEvent;

/**
 * Port sortant pour la publication asynchrone des evenements de domaine.
 */
public interface TrainingEventPublisher {
    void publierSeanceTerminee(SeanceTermineeEvent event);
}
