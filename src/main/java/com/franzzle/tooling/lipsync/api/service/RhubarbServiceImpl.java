package com.franzzle.tooling.lipsync.api.service;

import com.franzzle.tooling.lipsync.api.service.model.RhubarbDTO;
import io.smallrye.mutiny.Multi;
import org.apache.commons.exec.CommandLine;
import org.apache.commons.exec.DefaultExecutor;
import org.apache.commons.exec.ExecuteException;
import org.apache.commons.exec.ExecuteWatchdog;
import org.apache.commons.exec.LogOutputStream;
import org.apache.commons.exec.PumpStreamHandler;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@ApplicationScoped
public class RhubarbServiceImpl implements RhubarbService {
    public static final int FOUR_MINUTES = 4 * 60 * 1000;
    public static final String TEMPORARY_WAVFILE_FOR_UUID = "temporaryWavfileForUuid";
    public static final String TEMPORARY_TEXT_FILE_REPRESENTING_WAV = "temporaryTextFileRepresentingWav";

    @ConfigProperty(name = "app.rhubarb.dir", defaultValue = "/rhubarb")
    String rhubarbDir;

    @Override
    public Multi<String> wavTolipSync(RhubarbDTO rhubarbDTO) {
        return getObservableForLipsyncProcess(rhubarbDTO.getSourceUuid(),
                rhubarbDTO.getSourceInputPath(),
                rhubarbDTO.getDestinationOuputPath(),
                getRhubarbDir(),
                rhubarbDTO.getSpokenTextHint());
    }



    private Multi<String> getObservableForLipsyncProcess(String uuid,
                                                         String sourceDir,
                                                         String destDir,
                                                         String rhubarbToolDir,
                                                         String optionalTextWavRepresents) {
        return Multi.createFrom().emitter(emitter -> {
            final String uuidWavFile = String.format("%s.wav", uuid);
            final File sourceFileDir = new File(sourceDir);
            if (sourceFileDir.isFile()) {
                emitter.fail(new RuntimeException(String.format("Given sourcedir %s is a file and not a directory", sourceFileDir.getAbsolutePath())));
                return;
            }

            final File[] filesInSource = sourceFileDir.listFiles();
            if (filesInSource == null) {
                emitter.fail(new RuntimeException(String.format("No files found in source directory %s", sourceDir)));
                return;
            }


            boolean exists = Arrays.stream(filesInSource)
                    .anyMatch(file -> file.getName().contains(uuid));

            if (exists) {
                try {
                    final File temporaryWavfileForUuid = new File(sourceDir, uuidWavFile);
                    CommandLine cmdLine = new CommandLine(rhubarbToolDir + "/rhubarb");

                    final File jsonDestinationDir = new File(destDir);
                    if (!jsonDestinationDir.exists()) {
                        jsonDestinationDir.mkdirs();
                    }

                    Map<String, File> substitionMapToBuild = new HashMap<>();
                    if (optionalTextWavRepresents != null) {
                        final File textFileThatRepresentsWav = new File(sourceDir, String.format("%s.txt", uuid));
                        final Path pathToTextRepresentingWav = Paths.get(textFileThatRepresentsWav.toURI());
                        Files.write(pathToTextRepresentingWav, optionalTextWavRepresents.getBytes(StandardCharsets.UTF_8));
                        cmdLine.addArgument("-d");
                        cmdLine.addArgument(String.format("${%s}", TEMPORARY_TEXT_FILE_REPRESENTING_WAV));
                        substitionMapToBuild.put(TEMPORARY_TEXT_FILE_REPRESENTING_WAV, textFileThatRepresentsWav);
                    }
                    cmdLine.addArgument("-f");
                    cmdLine.addArgument("json");
                    cmdLine.addArgument(String.format("${%s}", TEMPORARY_WAVFILE_FOR_UUID));
                    cmdLine.addArgument("--machineReadable");
                    cmdLine.addArgument("-o");
                    final Path finalDestination = new File(jsonDestinationDir, String.format("%s.json", uuid)).toPath();
                    final Path temporaryDestination = Files.createTempFile(jsonDestinationDir.toPath(), uuid, ".json.tmp");
                    cmdLine.addArgument(temporaryDestination.toAbsolutePath().toString());

                    substitionMapToBuild.put(TEMPORARY_WAVFILE_FOR_UUID, temporaryWavfileForUuid);
                    cmdLine.setSubstitutionMap(substitionMapToBuild);

                    final DefaultExecutor executor = new DefaultExecutor();

                    final ExecuteWatchdog watchdog = new ExecuteWatchdog(FOUR_MINUTES);
                    executor.setWatchdog(watchdog);

                    final PumpStreamHandler streamHandler = new PumpStreamHandler(new LogOutputStream() {
                        @Override
                        protected void processLine(String line, int logLevel) {
                            emitter.emit(line);
                        }
                    });
                    executor.setStreamHandler(streamHandler);

                    try {
                        executor.execute(cmdLine);
                        Files.move(temporaryDestination, finalDestination, StandardCopyOption.REPLACE_EXISTING);
                    } catch (ExecuteException e) {
                        Files.deleteIfExists(temporaryDestination);
                        emitter.fail(e);
                        return;
                    } catch (Exception e) {
                        Files.deleteIfExists(temporaryDestination);
                        emitter.fail(e);
                        return;
                    }
                    try {
                        emitter.complete();
                    } catch (Exception e) {
                        emitter.fail(e);
                    }
                } catch (Exception e) {
                    emitter.fail(e);
                }
            } else {
                emitter.fail(new RuntimeException(String.format("Could not find wav file for uuid %s in %s", uuid, sourceDir)));
            }
        });
    }

    private String getRhubarbDir() {
        if(this.rhubarbDir.contains("Development")){
            return System.getProperty("user.home") + this.rhubarbDir;
        }
        return this.rhubarbDir;
    }
}
