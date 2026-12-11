
package com.ApniCompany.MonkeyJournal.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import org.bson.types.ObjectId;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "journalEntries")
@Data
@NoArgsConstructor
public class JournalEntry {

    @Id
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private ObjectId id;

    @NonNull
    private String title;

    @NonNull
    private String content;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime time;
}
