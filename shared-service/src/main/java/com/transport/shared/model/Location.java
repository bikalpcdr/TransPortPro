package com.transport.shared.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/20
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Location {
    private String address;
    private String landmark;
    private Double latitude;
    private Double longitude;
    private String city;
    private String state;
    private String pincode;
}
