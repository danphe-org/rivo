package com.danphe.rivo.web.client.safety;

import com.danphe.rivo.common.library.base.rest.RestResponse;
import com.danphe.rivo.service.api.PlayerSafetyService;
import com.danphe.rivo.service.api.PlayerSafetyService.Reason;
import com.danphe.rivo.service.api.PlayerSafetyService.Target;
import com.danphe.rivo.web.client.security.ClientUserPrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/client/player-safety")
public class PlayerSafetyController {
  private final PlayerSafetyService safety;

  public PlayerSafetyController(PlayerSafetyService safety) {
    this.safety = safety;
  }

  public record MatchTarget(@NotNull UUID matchRequestId, UUID responseId) {
    Target toTarget() {
      return new Target(matchRequestId.toString(), responseId == null ? null : responseId.toString());
    }
  }

  public record ReportRequest(@NotNull @Valid MatchTarget target, @NotNull Reason reason,
                              @Size(max = 500) String details) {}

  @PostMapping("/reports")
  public ResponseEntity<?> report(@Valid @RequestBody ReportRequest request,
      @AuthenticationPrincipal ClientUserPrincipal principal) {
    safety.report(actorId(principal), request.target().toTarget(), request.reason(), request.details());
    return RestResponse.ok(null);
  }

  @PostMapping("/blocks")
  public ResponseEntity<?> block(@Valid @RequestBody MatchTarget target,
      @AuthenticationPrincipal ClientUserPrincipal principal) {
    safety.block(actorId(principal), target.toTarget());
    return RestResponse.ok(null);
  }

  @GetMapping("/blocks")
  public ResponseEntity<?> blocks(@AuthenticationPrincipal ClientUserPrincipal principal) {
    return ResponseEntity.ok().cacheControl(CacheControl.noStore())
        .body(RestResponse.of(safety.getBlocks(actorId(principal))));
  }

  @DeleteMapping("/blocks/{blockedId}")
  public ResponseEntity<?> unblock(@PathVariable UUID blockedId,
      @AuthenticationPrincipal ClientUserPrincipal principal) {
    safety.unblock(actorId(principal), blockedId.toString());
    return RestResponse.ok(null);
  }

  private String actorId(ClientUserPrincipal principal) {
    return principal.getUser().getId();
  }
}
