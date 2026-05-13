package com.franzzle.tooling.lipsync.api.service;

import com.franzzle.tooling.lipsync.api.service.model.RhubarbDTO;
import io.smallrye.mutiny.Multi;

public interface RhubarbService {
    Multi<String> wavTolipSync(RhubarbDTO rhubarbDTO);

}
