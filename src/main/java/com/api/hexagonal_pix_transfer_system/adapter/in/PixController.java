package com.api.hexagonal_pix_transfer_system.adapter.in;

import com.api.hexagonal_pix_transfer_system.application.domain.Transfer;
import com.api.hexagonal_pix_transfer_system.application.port.in.IPixTransferUseCase;
import com.api.hexagonal_pix_transfer_system.application.port.in.TransferRequestDto;
import com.api.hexagonal_pix_transfer_system.application.port.in.TransferResponseDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pix")
public class PixController {

    private final IPixTransferUseCase pixTransferUseCase;

    public PixController(IPixTransferUseCase pixTransferUseCase) {
        this.pixTransferUseCase = pixTransferUseCase;
    }

    @PostMapping("/transfers")
    public ResponseEntity<TransferResponseDto> transfer(@Valid @RequestBody TransferRequestDto request) {
        Transfer result = pixTransferUseCase.execute(request);

        TransferResponseDto response = TransferResponseDto.builder()
                .transferId(result.getId())
                .payerName(result.getPayer().getHolderName())
                .receiverName(result.getReceiver().getHolderName())
                .amount(result.getAmount())
                .status(result.getStatus())
                .createdAt(result.getCreatedAt())
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
