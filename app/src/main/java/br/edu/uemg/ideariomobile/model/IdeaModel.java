package br.edu.uemg.ideariomobile.model;

import androidx.annotation.NonNull;

import java.io.Serializable;

public class IdeaModel implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String SYNC_LOCAL = "LOCAL";
    public static final String SYNC_PENDING = "PENDING";
    public static final String SYNC_SYNCED = "SYNCED";

    private long id;
    private String title;
    private String description;
    private String priority = Priority.LOW;
    private String status = IdeaStatus.IDEA;
    private long categoryId;
    private String categoryName;
    private String createdAt;
    private String updatedAt;

    private String photoPath;
    private String videoPath;
    private String sketchPath;
    private String audioPath;

    private Double latitude;
    private Double longitude;
    private String locationName;

    private Long remoteId;
    private String syncStatus = SYNC_LOCAL;

    public IdeaModel() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    public String getVideoPath() {
        return videoPath;
    }

    public void setVideoPath(String videoPath) {
        this.videoPath = videoPath;
    }

    public String getSketchPath() {
        return sketchPath;
    }

    public void setSketchPath(String sketchPath) {
        this.sketchPath = sketchPath;
    }

    public String getAudioPath() {
        return audioPath;
    }

    public void setAudioPath(String audioPath) {
        this.audioPath = audioPath;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public Long getRemoteId() {
        return remoteId;
    }

    public void setRemoteId(Long remoteId) {
        this.remoteId = remoteId;
    }

    public String getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(String syncStatus) {
        this.syncStatus = syncStatus;
    }

    public boolean isEditable() {
        return !IdeaStatus.COMPLETED.equals(status);
    }

    public boolean isArchived() {
        return IdeaStatus.ARCHIVED.equals(status);
    }

    public boolean hasLocation() {
        return latitude != null && longitude != null;
    }

    public boolean hasPhoto() {
        return photoPath != null && !photoPath.trim().isEmpty();
    }

    public boolean hasVideo() {
        return videoPath != null && !videoPath.trim().isEmpty();
    }

    public boolean hasSketch() {
        return sketchPath != null && !sketchPath.trim().isEmpty();
    }

    public boolean hasAudio() {
        return audioPath != null && !audioPath.trim().isEmpty();
    }

    @NonNull
    @Override
    public String toString() {
        return title != null ? title : "";
    }
}