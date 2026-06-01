package com.api.hexagonal_pix_transfer_system.application.port.in;

import com.api.hexagonal_pix_transfer_system.application.domain.Transfer;

public interface IPixTransferUseCase {
    Transfer execute(TransferRequestDto request);
}
