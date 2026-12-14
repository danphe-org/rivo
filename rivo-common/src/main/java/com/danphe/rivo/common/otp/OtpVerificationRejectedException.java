package com.danphe.rivo.common.otp;

import com.danphe.rivo.common.library.base.exception.AppException;

public class OtpVerificationRejectedException extends AppException {

  public OtpVerificationRejectedException(String message) {
    super(message);
  }
}
