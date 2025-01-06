package com.faal.controller;

import com.faal.annotations.F40gdaGatewayApi;
import com.faal.exceptions.BadRequestHttpException;
import com.faal.model.ProjectionModel;
import com.faal.model.MemoryAddressDto;
import com.faal.services.MemoryAddressService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.quartz.SchedulerException;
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
public class MemoryAddressController {

    @Autowired
    private MemoryAddressService memoryAddressService;

    @ApiOperation(value = "Create memoryAddress", notes = "An memoryAddress is ")
    @ApiResponses(value = {
        @ApiResponse(code = 201, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 500, message = "Internal server error during request processing")
    })
    @PostMapping(value = "/memory-address", consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity createMemoryAddress(
        @ApiParam(value = "MemoryAddress to create", required = true) @Valid @RequestBody MemoryAddressDto memoryAddress) throws SchedulerException {

        log.info("request to create memory address {}", memoryAddress);
        if (memoryAddress.getId() != null){
            return updateMemoryAddress(memoryAddress.getId(), memoryAddress);
        }

        try{
            memoryAddressService.validate(memoryAddress, false);
            memoryAddress = memoryAddressService.save(memoryAddress);
        }catch (BadRequestHttpException e){
            log.error("creating memoryAddress {}, error {}", memoryAddress, e.getMessage());
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }


        log.info("created MemoryAddress {}", memoryAddress);

        return ResponseEntity.of(Optional.of(memoryAddress));

    }

    @ApiOperation(value = "Read a memoryAddress by its Id", notes = "A memoryAddress is identified by its Id")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No memoryAddress found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/memory-address/{memoryAddressId}", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Optional<MemoryAddressDto> readMemoryAddressById(
        @ApiParam(value = "Name of the memoryAddress", required = true) @PathVariable(value = "memoryAddressId") Long memoryAddressId) {

        /* Getting memoryAddress */
        Optional<MemoryAddressDto> memoryAddress = memoryAddressService.findOne(memoryAddressId);

        log.info("[readMemoryAddressById]");
        return memoryAddress;
    }

    @ApiOperation(value = "Read al memoryAddress", notes = "A memoryAddress is identified by its Id")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No memoryAddress found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/memory-address", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Page<MemoryAddressDto> readMemoryAddress(Pageable pageable) {

        /* Getting memoryAddress */
        return memoryAddressService.findAll(pageable);
    }

    @ApiOperation(value = "Read al memoryAddress size", notes = "An memoryAddress is identified by its Id")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No memoryAddress found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/memory-address/size", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Long readMemoryAddressSize() {

        /* Getting memoryAddress */
        return memoryAddressService.count();
    }

    @ApiOperation(value = "Update a memoryAddress", notes = "Change memoryAddress description and/or permissions")
    @ApiResponses(value = {
        @ApiResponse(code = 204, message = "No content"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @PutMapping(value = "/memory-address/{memoryAddressId}", consumes = "application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @F40gdaGatewayApi
    public ResponseEntity<Object> updateMemoryAddress(
        @ApiParam(value = "MemoryAddress identifier to update", required = true) @PathVariable("memoryAddressId") Long memoryAddressId,
        @Valid
        @ApiParam(value = "MemoryAddress to update", required = true) @RequestBody MemoryAddressDto memoryAddress) throws SchedulerException {

        log.info("updateMemoryAddress start - memoryAddress: {}", memoryAddress);

        /* Setting memoryAddress ID */
        memoryAddress.setId(memoryAddressId);

        Optional<MemoryAddressDto> response;
        try{
            memoryAddressService.validate(memoryAddress, true);
            /* Updating memoryAddress */
            response = memoryAddressService.partialUpdate(memoryAddress);
        }catch (BadRequestHttpException e){
            log.error("updating memoryAddress {}, error {}", memoryAddress, e.getMessage());
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }

        log.info("updateMemoryAddress end ok - memoryAddressId: {}", memoryAddress.getId());

        return ResponseEntity.ok(response.orElse(null));
    }

    @ApiOperation(value = "Delete a memoryAddress", notes = "Delete the memoryAddress in the module and the IAM if no one use it")
    @ApiResponses(value = {
        @ApiResponse(code = 204, message = "MemoryAddress is successfully deleted"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No memoryAddress found for the given identifier"),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @DeleteMapping(value = "/memory-address/{memoryAddressId}", produces = "application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @F40gdaGatewayApi
    public void deleteMemoryAddress(
        @ApiParam(value = "MemoryAddress identifier", required = true) @PathVariable(value = "memoryAddressId") Long memoryAddressId) {

        log.info("deleteMemoryAddress start - memoryAddressId: {}", memoryAddressId);

        /* Deleting memoryAddress */
        memoryAddressService.delete(memoryAddressId);

        log.info("deleteMemoryAddress end ok - memoryAddressId: {}", memoryAddressId);
    }

    @ApiOperation(value = "Read all for autocomplete")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No broker found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/memory-address/autocomplete", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public List<ProjectionModel> readMemoryAddressAutocomplete() {

        return memoryAddressService.readMemoryAddresssAutocomplete();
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
    @GetMapping(value = "/memory-address/filter", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Page<MemoryAddressDto> filterMemoryAddress(@ApiParam(value = "name" , required = false)@RequestParam(value = "name", required = false) String name,
                                         @ApiParam(value = "address" , required = false)@RequestParam(value = "address", required = false) String address,
                                         @ApiParam(value = "creationDateStart" , required = false) @RequestParam(value = "creationDateStart", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime creationDateStart,
                                         @ApiParam(value = "creationDateEnd" , required = false) @RequestParam(value = "creationDateEnd", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime creationDateEnd,
                                         @ApiParam(value = "lastUpdateStart" , required = false) @RequestParam(value = "lastUpdateStart", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime lastUpdateStart,
                                         @ApiParam(value = "lastUpdateEnd" , required = false) @RequestParam(value = "lastUpdateEnd", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime lastUpdateEnd,
                                         @ApiParam(value = "deviceId" , required = false) @RequestParam(value = "deviceId", required = false) Long deviceId,
                                         Pageable pageable) {

        /* Getting deviceList */
        return memoryAddressService.readMemoryAddressByFilters(name, address, creationDateStart, creationDateEnd, lastUpdateStart, lastUpdateEnd, deviceId, pageable);

    }
}




