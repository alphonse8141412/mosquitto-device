package com.faal.controller;

import com.faal.annotations.F40gdaGatewayApi;
import com.faal.exceptions.BadRequestHttpException;
import com.faal.model.AggregationAutoComplete;
import com.faal.model.BrokerDto;
import com.faal.model.DeviceTypeDto;
import com.faal.services.DeviceTypeService;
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
public class DeviceTypeController {

    @Autowired
    private DeviceTypeService deviceTypeService;

    @ApiOperation(value = "Create deviceType", notes = "An deviceType is ")
    @ApiResponses(value = {
        @ApiResponse(code = 201, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 500, message = "Internal server error during request processing")
    })
    @PostMapping(value = "/device-type", consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity createDeviceType(
        @ApiParam(value = "DeviceType to create", required = true) @Valid @RequestBody DeviceTypeDto deviceType) {


        if(deviceType.getId() != null){
            return updateDeviceType(deviceType.getId(), deviceType);
        }

        try{
            log.info("request to create deviceType {}", deviceType);

            deviceType = deviceTypeService.save(deviceType);
        }catch (BadRequestHttpException e){
            log.error("creating deviceType {}, error {}", deviceType, e.getMessage());
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }


        log.info("created DeviceType {}", deviceType);

        return ResponseEntity.of(Optional.of(deviceType));

    }

    @ApiOperation(value = "Read a deviceType by its Id", notes = "A deviceType is identified by its Id")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No deviceType found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/device-type/{deviceTypeId}", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Optional<DeviceTypeDto> readDeviceTypeById(
        @ApiParam(value = "Name of the deviceType", required = true) @PathVariable(value = "deviceTypeId") Long deviceTypeId) {

        /* Getting deviceType */
        Optional<DeviceTypeDto> deviceType = deviceTypeService.findOne(deviceTypeId);

        log.info("[readDeviceTypeById]");
        return deviceType;
    }

    @ApiOperation(value = "Read al deviceTypes", notes = "A deviceType is identified by its Id")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No deviceType found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/device-types", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Page<DeviceTypeDto> readDeviceTypes(Pageable pageable) {

        /* Getting deviceType */
        return deviceTypeService.findAll(pageable);
    }

    @ApiOperation(value = "Read al deviceType size", notes = "An deviceType is identified by its Id")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No deviceType found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/device-type/size", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Long readDeviceTypeSize() {

        /* Getting deviceType */
        return deviceTypeService.count();
    }

    @ApiOperation(value = "Update a deviceType", notes = "Change deviceType description and/or permissions")
    @ApiResponses(value = {
        @ApiResponse(code = 204, message = "No content"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @PutMapping(value = "/device-type/{deviceTypeId}", consumes = "application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @F40gdaGatewayApi
    public ResponseEntity<DeviceTypeDto> updateDeviceType(
        @ApiParam(value = "DeviceType identifier to update", required = true) @PathVariable("deviceTypeId") Long deviceTypeId,
        @Valid
        @ApiParam(value = "DeviceType to update", required = true) @RequestBody DeviceTypeDto deviceType) {

        log.info("updateDeviceType start - deviceType: {}", deviceType);

        /* Setting deviceType ID */
        deviceType.setId(deviceTypeId);

        /* Updating deviceType */
        Optional<DeviceTypeDto> response = deviceTypeService.partialUpdate(deviceType);

        log.info("updateDeviceType end ok - deviceTypeId: {}", deviceType.getId());

        return ResponseEntity.ok(response.orElse(null));
    }

    @ApiOperation(value = "Delete a deviceType", notes = "Delete the deviceType in the module and the IAM if no one use it")
    @ApiResponses(value = {
        @ApiResponse(code = 204, message = "DeviceType is successfully deleted"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No deviceType found for the given identifier"),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @DeleteMapping(value = "/device-type/{deviceTypeId}", produces = "application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @F40gdaGatewayApi
    public void deleteDeviceType(
        @ApiParam(value = "DeviceType identifier", required = true) @PathVariable(value = "deviceTypeId") Long deviceTypeId) {

        log.info("deleteDeviceType start - deviceTypeId: {}", deviceTypeId);

        /* Deleting deviceType */
        deviceTypeService.delete(deviceTypeId);

        log.info("deleteDeviceType end ok - deviceTypeId: {}", deviceTypeId);

    }

    @ApiOperation(value = "Read all for autocomplete")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No broker found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/device-type/autocomplete", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public List<AggregationAutoComplete> readDeviceTypeAutocomplete(Pageable pageable) {

        return deviceTypeService.readDeviceTypesAutocomplete();
    }

    @ApiOperation(value = "Read paginated value by filters")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "page", dataType = "integer", paramType = "query", value = "Results page you want to retrieve (0..N)"),
        @ApiImplicitParam(name = "size", dataType = "integer", paramType = "query", value = "Number of records per page."),
        @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
            value = "Sorting criteria in the format: property(,asc|desc). " + "Default sort order is ascending. " + "Multiple sort criteria are supported.")})
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/device-type/filter", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Page<DeviceTypeDto> filterDeviceTypes(@ApiParam(value = "name" , required = false)@RequestParam(value = "name", required = false) String name,
                                         @ApiParam(value = "creationDateStart" , required = false) @RequestParam(value = "creationDateStart", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime creationDateStart,
                                         @ApiParam(value = "creationDateEnd" , required = false) @RequestParam(value = "creationDateEnd", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime creationDateEnd,
                                         @ApiParam(value = "lastUpdateStart" , required = false) @RequestParam(value = "lastUpdateStart", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime lastUpdateStart,
                                         @ApiParam(value = "lastUpdateEnd" , required = false) @RequestParam(value = "lastUpdateEnd", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime lastUpdateEnd,
                                         Pageable pageable) {

        /* Getting deviceList */
        return deviceTypeService.readDeviceTypesByFilters(name, creationDateStart, creationDateEnd, lastUpdateStart, lastUpdateEnd, pageable);

    }
}




