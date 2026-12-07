package com.jacobo.cinekt.catalog.domain.model.valueobjects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import org.junit.jupiter.api.Test;

import com.jacobo.cinekt.shared.domain.model.exceptions.InvalidRequestException;

class SlugTest {

    @Test
    void aTitleLosesItsAccentsPunctuationAndCapitalsToBecomeAPublicUrl() {
        // Arrange, Act
        var slug = Slug.from("Amélie: El Fabuloso Destino");

        // Assert
        assertThat(slug.value()).isEqualTo("amelie-el-fabuloso-destino");
    }

    @Test
    void aSuffixDisambiguatesTwoTitlesThatProduceTheSameSlug() {
        // Arrange, Act
        var slug = Slug.from("The Batman").withSuffix("2022");

        // Assert
        assertThat(slug.value()).isEqualTo("the-batman-2022");
    }

    @Test
    void aTitleWithoutAnyUsableCharacterIsRejected() {
        // Arrange, Act
        var thrown = catchThrowable(() -> Slug.from("***"));

        // Assert
        assertThat(thrown).isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void aValueThatIsNotAlreadyNormalizedCannotBecomeASlug() {
        // Arrange, Act
        var thrown = catchThrowable(() -> new Slug("Esto No Es Un Slug"));

        // Assert
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void anEmptySuffixIsRejectedInsteadOfLeavingATrailingHyphen() {
        // Arrange
        var slug = Slug.from("The Batman");

        // Act
        var thrown = catchThrowable(() -> slug.withSuffix(""));

        // Assert
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }
}
