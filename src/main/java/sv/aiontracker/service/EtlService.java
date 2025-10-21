package sv.aiontracker.service;

import sv.aiontracker.model.LogParseResult;

public interface EtlService {
    void processAndLoad(LogParseResult parseResult);
}
