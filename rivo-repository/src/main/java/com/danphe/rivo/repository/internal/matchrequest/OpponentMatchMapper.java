package com.danphe.rivo.repository.internal.matchrequest;

import com.danphe.rivo.common.library.base.filter.AbstractFilter;
import com.danphe.rivo.common.matchrequest.ConfirmedMatchDomain;
import com.danphe.rivo.common.matchrequest.MatchRequestResponseDomain;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface OpponentMatchMapper {
  MatchRequestResponseDomain findResponseById(
      @Param("requestId") String requestId, @Param("responseId") String responseId);

  MatchRequestResponseDomain findResponseByUser(
      @Param("requestId") String requestId, @Param("responderId") String responderId);

  List<MatchRequestResponseDomain> searchResponses(
      @Param("requestId") String requestId, @Param("viewerId") String viewerId, @Param("filter") AbstractFilter filter);

  int countResponses(@Param("requestId") String requestId, @Param("viewerId") String viewerId);

  void insertResponse(MatchRequestResponseDomain response);

  ConfirmedMatchDomain findMatch(@Param("requestId") String requestId);

  String findConsentingOpponentPhone(
      @Param("requestId") String requestId, @Param("requesterId") String requesterId);

  void insertMatch(ConfirmedMatchDomain match);
}
