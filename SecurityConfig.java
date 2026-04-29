package com.zerovault.dto;

public class SearchResultResponse {

    private FileInfoResponse file;
    private long score;

    public SearchResultResponse(FileInfoResponse file, long score) {
        this.file = file;
        this.score = score;
    }

    public FileInfoResponse getFile() {
        return file;
    }

    public long getScore() {
        return score;
    }
}
