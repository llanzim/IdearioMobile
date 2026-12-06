package br.edu.uemg.ideariomobile.utils;

import android.content.Context;
import android.media.MediaMetadataRetriever;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Build;

import java.io.File;
import java.io.IOException;
import java.util.Locale;

public class AudioHelper {

    public interface PlaybackListener {
        void onStarted();
        void onPaused();
        void onCompleted();
        void onError(String message);
    }

    private MediaRecorder recorder;
    private String recordingPath;
    private boolean recording = false;

    private MediaPlayer player;
    private String playingPath;

    @SuppressWarnings("deprecation")
    public boolean startRecording(Context context) {
        stopPlayback();
        cancelRecording();

        try {
            File audioFile = MediaFileHelper.createAudioFile(context);
            recordingPath = audioFile.getAbsolutePath();

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                recorder = new MediaRecorder(context);
            } else {
                recorder = new MediaRecorder();
            }

            recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            recorder.setAudioEncodingBitRate(96000);
            recorder.setAudioSamplingRate(44100);
            recorder.setOutputFile(recordingPath);

            recorder.prepare();
            recorder.start();
            recording = true;
            return true;
        } catch (IOException | RuntimeException e) {
            cancelRecording();
            return false;
        }
    }

    public String stopRecording() {
        if (!recording || recorder == null) {
            return null;
        }

        String savedPath = recordingPath;
        boolean stoppedOk = false;
        try {
            recorder.stop();
            stoppedOk = true;
        } catch (RuntimeException ignored) {
            // Pode ocorrer se o usuário parar em menos de 1 segundo
            stoppedOk = false;
        } finally {
            releaseRecorder();
            recording = false;
            recordingPath = null;
        }

        if (stoppedOk && MediaFileHelper.isValidFile(savedPath)) {
            return savedPath;
        }
        MediaFileHelper.deleteFileSafely(savedPath);
        return null;
    }

    public void cancelRecording() {
        String tempPath = recordingPath;
        if (recorder != null) {
            try {
                if (recording) {
                    recorder.stop();
                }
            } catch (RuntimeException ignored) {
            } finally {
                releaseRecorder();
            }
        }
        recording = false;
        recordingPath = null;
        MediaFileHelper.deleteFileSafely(tempPath);
    }

    private void releaseRecorder() {
        if (recorder != null) {
            try {
                recorder.reset();
            } catch (RuntimeException ignored) {
            }
            try {
                recorder.release();
            } catch (RuntimeException ignored) {
            }
            recorder = null;
        }
    }

    public boolean isRecording() {
        return recording;
    }

    public void togglePlayback(String path, PlaybackListener listener) {
        if (!MediaFileHelper.isValidFile(path)) {
            if (listener != null) {
                listener.onError("Arquivo de áudio não encontrado.");
            }
            return;
        }

        // Se já está tocando o mesmo arquivo, pausa
        if (player != null && path.equals(playingPath)) {
            try {
                if (player.isPlaying()) {
                    player.pause();
                    if (listener != null) {
                        listener.onPaused();
                    }
                } else {
                    player.start();
                    if (listener != null) {
                        listener.onStarted();
                    }
                }
                return;
            } catch (IllegalStateException e) {
                stopPlayback();
            }
        }

        // Inicia reprodução do zero
        stopPlayback();
        try {
            player = new MediaPlayer();
            player.setDataSource(path);
            player.setOnCompletionListener(mp -> {
                if (listener != null) {
                    listener.onCompleted();
                }
            });
            player.setOnErrorListener((mp, what, extra) -> {
                stopPlayback();
                if (listener != null) {
                    listener.onError("Não foi possível reproduzir esta nota de voz.");
                }
                return true;
            });
            player.prepare();
            player.start();
            playingPath = path;
            if (listener != null) {
                listener.onStarted();
            }
        } catch (IOException | RuntimeException e) {
            stopPlayback();
            if (listener != null) {
                listener.onError("Não foi possível reproduzir esta nota de voz.");
            }
        }
    }

    public void pausePlayback() {
        if (player != null) {
            try {
                if (player.isPlaying()) {
                    player.pause();
                }
            } catch (IllegalStateException ignored) {
            }
        }
    }

    public void stopPlayback() {
        if (player != null) {
            try {
                if (player.isPlaying()) {
                    player.stop();
                }
            } catch (IllegalStateException ignored) {
            }
            try {
                player.reset();
            } catch (RuntimeException ignored) {
            }
            try {
                player.release();
            } catch (RuntimeException ignored) {
            }
            player = null;
        }
        playingPath = null;
    }

    public boolean isPlaying() {
        try {
            return player != null && player.isPlaying();
        } catch (IllegalStateException e) {
            return false;
        }
    }

    public int getCurrentPosition() {
        try {
            return player != null ? player.getCurrentPosition() : 0;
        } catch (IllegalStateException e) {
            return 0;
        }
    }

    public int getDuration() {
        try {
            return player != null ? player.getDuration() : 0;
        } catch (IllegalStateException e) {
            return 0;
        }
    }

    public void seekTo(int positionMs) {
        if (player != null) {
            try {
                player.seekTo(Math.max(0, positionMs));
            } catch (IllegalStateException ignored) {
            }
        }
    }

    public void releaseAll() {
        cancelRecording();
        stopPlayback();
    }

    public static long getAudioDurationMillis(String path) {
        if (!MediaFileHelper.isValidFile(path)) {
            return 0L;
        }
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(path);
            String durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            return durationStr != null ? Long.parseLong(durationStr) : 0L;
        } catch (RuntimeException e) {
            return 0L;
        } finally {
            try {
                retriever.release();
            } catch (IOException | RuntimeException ignored) {
            }
        }
    }

    public static String formatDuration(long millis) {
        long totalSeconds = Math.max(0L, millis / 1000L);
        long minutes = totalSeconds / 60L;
        long seconds = totalSeconds % 60L;
        return String.format(Locale.US, "%02d:%02d", minutes, seconds);
    }
}