package com.trinet.assistant.dto;

public class SourceDto {

    private String documentName;
    private Integer pageNumber;

    public SourceDto() {
    }

    public SourceDto(String documentName, Integer pageNumber) {
        this.documentName = documentName;
        this.pageNumber = pageNumber;
    }

    public String getDocumentName() { return documentName; }
    public void setDocumentName(String documentName) { this.documentName = documentName; }

    public Integer getPageNumber() { return pageNumber; }
    public void setPageNumber(Integer pageNumber) { this.pageNumber = pageNumber; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SourceDto)) return false;
        SourceDto other = (SourceDto) o;
        return java.util.Objects.equals(documentName, other.documentName)
                && java.util.Objects.equals(pageNumber, other.pageNumber);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(documentName, pageNumber);
    }
}
