package dev.ted.tddgame.jeslib;

import dev.ted.tddgame.domain.MemberId;
import dev.ted.tddgame.domain.MemberRegistered;
import dev.ted.tddgame.domain.Username;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class EventTest {

    @Test
    void allEventComponentsThatAreTagsConvertedToStrings() {
        UUID uuid = UUID.randomUUID();
        Event event = new MemberRegistered(
                new Username("member_username"),
                new MemberId(uuid));

        Set<String> tagStrings = event.tags();

        assertThat(tagStrings)
                .containsExactlyInAnyOrder(
                        "username:member_username",
                        "member:" + uuid);
    }

    @Test
    void tagsIncludesComponentThatImplementsTagViaSubInterface() {
        Event event = new IndirectTaggedEvent(new IndirectTagId("42"));

        assertThat(event.tags())
                .as("Tag implemented via a sub-interface of Tag should be included")
                .containsExactly("indirect:42");
    }

    @Test
    void tagsIncludesComponentDeclaredAsTagInterface() {
        Event event = new TaggedEvent(new IndirectTagId("42"));

        assertThat(event.tags())
                .as("Component declared as the Tag interface itself should be included")
                .containsExactly("indirect:42");
    }

    record TaggedEvent(Tag tag) implements Event {
    }

    interface DirectSubinterfaceOfTag extends Tag {
    }

    record IndirectTagId(String value) implements DirectSubinterfaceOfTag {
        @Override
        public String asString() {
            return "indirect:" + value;
        }

    }

    record IndirectTaggedEvent(IndirectTagId id) implements Event {
    }

}