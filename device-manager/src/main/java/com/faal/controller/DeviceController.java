package com.faal.controller;

import com.faal.annotations.F40gdaGatewayApi;
import com.faal.enumerate.DeviceStatus;
import com.faal.exceptions.BadRequestHttpException;
import com.faal.model.ProjectionModel;
import com.faal.model.DeviceDto;
import com.faal.services.DeviceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/v1")
@Api(value = "/v1")
@CrossOrigin()
public class DeviceController {

    @Autowired
    private DeviceService deviceService;

    @ApiOperation(value = "Create device", notes = "An device is ")
    @ApiResponses(value = {
        @ApiResponse(code = 201, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 500, message = "Internal server error during request processing")
    })
    @PostMapping(value = "/device", consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity createDevice(
        @ApiParam(value = "Device to create", required = true) @Valid @RequestBody DeviceDto device) {


        if (device.getId() != null){
            return this.updateDevice(device.getId(), device);
        }

        log.info("request to create device {}", device);
        try{
            device = deviceService.save(device);
        }catch (BadRequestHttpException e){
            log.error("creating device {}, error {}", device, e.getMessage());
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }


        log.info("created Device {}", device);

        return ResponseEntity.of(Optional.of(device));

    }

    @ApiOperation(value = "Read a device by its Id", notes = "A device is identified by its Id")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No device found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/device/{deviceId}", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Optional<DeviceDto> readDeviceById(
        @ApiParam(value = "Name of the device", required = true) @PathVariable(value = "deviceId") Long deviceId) {

        /* Getting device */
        Optional<DeviceDto> device = deviceService.findOne(deviceId);

        log.info("[readDeviceById]");
        return device;
    }

    @ApiOperation(value = "Read al devices", notes = "A device is identified by its Id")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No device found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/devices", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Page<DeviceDto> readDevices(Pageable pageable) {

        /* Getting device */
        return deviceService.findAll(pageable);
    }

    @ApiOperation(value = "Read al device size", notes = "An device is identified by its Id")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No device found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/device/size", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Long readDeviceSize() {

        /* Getting device */
        return deviceService.count();
    }

    @ApiOperation(value = "Update a device", notes = "Change device description and/or permissions")
    @ApiResponses(value = {
        @ApiResponse(code = 204, message = "No content"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @PutMapping(value = "/device/{deviceId}", consumes = "application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @F40gdaGatewayApi
    public ResponseEntity<DeviceDto> updateDevice(
        @ApiParam(value = "Device identifier to update", required = true) @PathVariable("deviceId") Long deviceId,
        @Valid
        @ApiParam(value = "Device to update", required = true) @RequestBody DeviceDto device) {

        log.info("updateDevice start - device: {}", device);

        /* Setting device ID */
        device.setId(deviceId);

        /* Updating device */
        Optional<DeviceDto> response = deviceService.partialUpdate(device);

        log.info("updateDevice end ok - deviceId: {}", device.getId());

        return ResponseEntity.ok(response.orElse(null));
    }

    @ApiOperation(value = "Delete a device", notes = "Delete the device in the module and the IAM if no one use it")
    @ApiResponses(value = {
        @ApiResponse(code = 204, message = "Device is successfully deleted"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No device found for the given identifier"),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @DeleteMapping(value = "/device/{deviceId}", produces = "application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @F40gdaGatewayApi
    public void deleteDevice(
        @ApiParam(value = "Device identifier", required = true) @PathVariable(value = "deviceId") Long deviceId) {

        log.info("deleteDevice start - deviceId: {}", deviceId);

        /* Deleting device */
        deviceService.delete(deviceId);

        log.info("deleteDevice end ok - deviceId: {}", deviceId);
    }

    @ApiOperation(value = "Read paginated action-request by filters")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "page", dataType = "integer", paramType = "query", value = "Results page you want to retrieve (0..N)"),
        @ApiImplicitParam(name = "size", dataType = "integer", paramType = "query", value = "Number of records per page."),
        @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
            value = "Sorting criteria in the format: property(,asc|desc). " + "Default sort order is ascending. " + "Multiple sort criteria are supported.")})
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/device/filter", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Page<DeviceDto> filterDevices(@ApiParam(value = "code" , required = false)@RequestParam(value = "code", required = false) String code,
                                         @ApiParam(value = "name" , required = false)@RequestParam(value = "name", required = false) String name,
                                         @ApiParam(value = "creationDateStart" , required = false) @RequestParam(value = "creationDateStart", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime creationDateStart,
                                         @ApiParam(value = "creationDateEnd" , required = false) @RequestParam(value = "creationDateEnd", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime creationDateEnd,
                                         @ApiParam(value = "lastUpdateStart" , required = false) @RequestParam(value = "lastUpdateStart", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime lastUpdateStart,
                                         @ApiParam(value = "lastUpdateEnd" , required = false) @RequestParam(value = "lastUpdateEnd", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime lastUpdateEnd,
                                         @ApiParam(value = "ipAddress" , required = false) @RequestParam(value = "ipAddress", required = false) String ipAddress,
                                         @ApiParam(value = "serialAddress" , required = false) @RequestParam(value = "serialAddress", required = false) String serialAddress,
                                         @ApiParam(value = "model" , required = false) @RequestParam(value = "model", required = false) String model,
                                         @ApiParam(value = "producer" , required = false) @RequestParam(value = "producer", required = false) String producer,
                                         @ApiParam(value = "status" , required = false) @RequestParam(value = "status", required = false) DeviceStatus status,
                                         @ApiParam(value = "location" , required = false) @RequestParam(value = "location", required = false) String location,
                                         @ApiParam(value = "memoryAddress" , required = false) @RequestParam(value = "memoryAddress", required = false) List<Long> memoryAddress,
                                         @ApiParam(value = "topicIn" , required = false) @RequestParam(value = "topicIn", required = false) Long  topicIn,
                                         @ApiParam(value = "topicOut" , required = false) @RequestParam(value = "topicOut", required = false) Long  topicOut,
                                         @ApiParam(value = "deviceType" , required = false) @RequestParam(value = "deviceType", required = false) String deviceType,
                                         Pageable pageable) {

        /* Getting deviceList */
        return deviceService.readDevicesByFilters(name, code, creationDateStart, creationDateEnd, lastUpdateStart, lastUpdateEnd, ipAddress, serialAddress, model, producer, status, location, memoryAddress, topicIn, topicOut, deviceType, pageable);

    }

    @ApiOperation(value = "Read all for autocomplete")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No broker found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/device/autocomplete", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public List<ProjectionModel> readDeviceAutocomplete(
        @ApiParam(value = "codes")@RequestParam(value = "codes", required = false) List<String> codes,
        @ApiParam(value = "names")@RequestParam(value = "names", required = false) List<String> names
        ) {

        return deviceService.readDevicesAutocomplete(names, codes);
    }
}




