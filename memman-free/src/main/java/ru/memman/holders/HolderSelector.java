package ru.memman.holders;

import ru.memman.enums.Localisation;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@Setter
@Getter
public class HolderSelector {
    final private TextHolderRu textHolderRu;
    final private TextHolderEn textHolderEn;
    final private TextHolderBy textHolderBy;

    public HolderSelector(TextHolderRu textHolderRu, TextHolderEn textHolderEn, TextHolderBy textHolderBy) {
        this.textHolderRu = textHolderRu;
        this.textHolderEn = textHolderEn;
        this.textHolderBy = textHolderBy;
    }
    public AbstractTextHolder chooseLocalisation(String localisation){
        Localisation loc = Localisation.RU;
        for (Localisation local :
                Localisation.values()) {
            if (Objects.equals(localisation.toUpperCase(), local.name())) {
                loc = local;
                break;
            }
        }
        switch (loc){
            case EN -> {
                return getTextHolderEn();
            }
            case BY -> {
                return getTextHolderBy();
            }
            default -> {
                return getTextHolderRu();
            }
        }
    }
}
