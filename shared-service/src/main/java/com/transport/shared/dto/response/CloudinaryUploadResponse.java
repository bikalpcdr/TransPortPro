package com.transport.shared.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/22
 */
@Getter
@AllArgsConstructor
public class CloudinaryUploadResponse {
    private String imageUrl;
    private String publicId;
}
