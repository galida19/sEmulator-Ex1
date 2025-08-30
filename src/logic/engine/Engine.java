package logic.engine;

import logic.execution.ExecutionRunDto;
import logic.loading.LoadResult;
import logic.program.Program;
import logic.program.ProgramDescription;
import java.nio.file.Path;
import java.util.List;

public interface Engine {
    LoadResult loadProgramDetails(Path path);
    ProgramDescription displayProgram();
    ProgramDescription expand(int desiredDegreeOfExpand);
    ExecutionRunDto runProgram(int desiredDegreeOfExpand, Long ... input);
    List<ExecutionRunDto> historyDisplay();
    Program getProgram();
}
