    package com.neerfin.backend.delivery.serviceability.dto;

    public class DeliveryCheckResponse {
        private String postalCode;
        private boolean serviceable;
        private String message;
        private String areaName;
        private String city;
        private String district;
        private String state;

        public DeliveryCheckResponse(String postalCode, boolean serviceable, String message,
                                     String areaName, String city, String district, String state) {
            this.postalCode = postalCode;
            this.serviceable = serviceable;
            this.message = message;
            this.areaName = areaName;
            this.city = city;
            this.district = district;
            this.state = state;
        }
        public String getPostalCode() { return postalCode; }
        public boolean isServiceable() { return serviceable; }
        public String getMessage() { return message; }
        public String getAreaName() { return areaName; }
        public String getCity() { return city; }
        public String getDistrict() { return district; }
        public String getState() { return state; }
    }
