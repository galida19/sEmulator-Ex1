package logic.engine;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import logic.execution.ExecutionRunDto;
import logic.execution.ProgramExecutor;
import logic.execution.ProgramExecutorImpl;
import logic.loading.LoadResult;
import logic.mapping.ProgramMapper;
import logic.program.Program;
import logic.program.ProgramDescription;
import logic.xmlFile.SProgram;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class SystemEngine implements Engine {
    private Program program = null;
    private boolean isLoaded = false;
    private List<ExecutionRunDto> allRuns = new ArrayList<>();

    @Override
    public ProgramDescription displayProgram(){
        return new ProgramDescription (program);
    }

    @Override
    public ProgramDescription expand(int desiredDegreeOfExpand){
        Program expandedProgram = program.expandProgram(program,desiredDegreeOfExpand);
        ProgramDescription programDto = new ProgramDescription(expandedProgram);
        return programDto;
    }

    @Override
    public LoadResult loadProgramDetails(Path path) {

        if (path == null) {
            return new LoadResult(false, "Error: No path was provided. Please choose option 1 to try again.");
        }
        if (!isXml(path)) {
            return new LoadResult(false, "Error: File must have .xml extension. Please choose option 1 to try again.");
        }
        if (!Files.exists(path)) {
            return new LoadResult(false, "Error: File " + path.getFileName() + " does not exist. Please choose option 1 to try again.");
        }
        if (!Files.isRegularFile(path) || !Files.isReadable(path)) {
            return new LoadResult(false, "Error: File is not a readable regular file. Please choose option 1 to try again.");
        }


        final SProgram sProgram;
        try {
            JAXBContext ctx = JAXBContext.newInstance(SProgram.class);
            Unmarshaller um = ctx.createUnmarshaller();
            sProgram = (SProgram) um.unmarshal(path.toFile());
        } catch (JAXBException e) {
            return new LoadResult(false, "Error while parsing XML: " + e.getMessage());
        }


        final Program mapped;
        try {
            mapped = ProgramMapper.toProgramImpl(sProgram);
        } catch (RuntimeException ex) {
            return new LoadResult(false, "Error while mapping XML to model: " + ex.getMessage());
        }

        boolean valid;
        try {
            valid = mapped.validate();
        } catch (RuntimeException ex) {
            return new LoadResult(false, "Error while validating program: " + ex.getMessage());
        }
        if (!valid) {
            return new LoadResult(false, "Error: Program is not valid (broken label reference or duplicate label)");
        }

        this.program = mapped;
        this.isLoaded = true;

        return new LoadResult(true, "Program loaded successfully");
    }


    private static boolean isXml(Path path) {
        String name = path.getFileName().toString();
        int dot = name.lastIndexOf('.');
        if (dot < 0) return false;
        String ext = name.substring(dot + 1).toLowerCase();
        return ext.equals("xml");
    }


    @Override
    public ExecutionRunDto runProgram(int desiredDegreeOfExpand, Long ... input){
        Program programToRun = program.expandProgram(program,desiredDegreeOfExpand);
        ProgramExecutor programExecutor = new ProgramExecutorImpl(programToRun);
        long runNumber = this.allRuns.size()+1;

        ExecutionRunDto runResult = programExecutor.run(desiredDegreeOfExpand, runNumber, input);
        this.allRuns.add(runResult);
        return runResult;
    }


    @Override
    public List<ExecutionRunDto> historyDisplay(){
        return allRuns;
    }

    @Override
    public Program getProgram() {
        return program;
    }
}
