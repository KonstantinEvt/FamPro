package ru.memman.holders;

import lombok.Getter;
import org.springframework.stereotype.Component;
import ru.memman.enums.Localisation;
import ru.memman.transcriters.AbstractTranscripter;

@Getter
@Component
public class TranscriptHolder {
    private final AbstractTranscripter rusTranscript;
    private final AbstractTranscripter englishTranscript;
    private final AbstractTranscripter blrTranscript;

    public TranscriptHolder(AbstractTranscripter rusTranscript, AbstractTranscripter englishTranscript, AbstractTranscripter blrTranscript) {
        this.rusTranscript = rusTranscript;
        this.englishTranscript = englishTranscript;
        this.blrTranscript = blrTranscript;
    }

    public AbstractTranscripter getTranscript(Localisation localisation) {
        switch (localisation) {
            case RU -> {
                return rusTranscript;
            }
            case BY -> {
                return blrTranscript;
            }
            default -> {
                return englishTranscript;
            }
        }


    }}
