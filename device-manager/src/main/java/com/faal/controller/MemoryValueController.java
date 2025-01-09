package com.faal.controller;

import com.faal.annotations.F40gdaGatewayApi;
import com.faal.exceptions.BadRequestHttpException;
import com.faal.model.ProjectionModel;
import com.faal.model.MemoryValueDto;
import com.faal.services.MemoryValueService;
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
public class MemoryValueController {

    @Autowired
    private MemoryValueService memoryValueService;

    @ApiOperation(value = "Create memoryValue", notes = "An memoryValue is ")
    @ApiResponses(value = {
        @ApiResponse(code = 201, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 500, message = "Internal server error during request processing")
    })
    @PostMapping(value = "/memory-value", consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity createMemoryValue(
        @ApiParam(value = "MemoryValue to create", required = true) @Valid @RequestBody MemoryValueDto memoryValue) {

        if (memoryValue.getId() != null){
            return updateMemoryValue(memoryValue.getId(), memoryValue);
        }

        log.info("request to create memoryValue {}", memoryValue);

        try{
            memoryValue = memoryValueService.save(memoryValue);
        }catch (BadRequestHttpException e){
            log.error("create MemoryValue {}, error {}", memoryValue, e.getMessage());
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }


        log.info("created MemoryValue {}", memoryValue);

        return ResponseEntity.of(Optional.of(memoryValue));

    }

    @ApiOperation(value = "Read a memoryValue by its Id", notes = "A memoryValue is identified by its Id")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No memoryValue found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/memory-value/{memoryValueId}", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Optional<MemoryValueDto> readMemoryValueById(
        @ApiParam(value = "Name of the memoryValue", required = true) @PathVariable(value = "memoryValueId") Long memoryValueId) {

        /* Getting memoryValue */
        Optional<MemoryValueDto> memoryValue = memoryValueService.findOne(memoryValueId);

        log.info("[readMemoryValueById]");
        return memoryValue;
    }

    @ApiOperation(value = "Read al memoryValues", notes = "A memoryValue is identified by its Id")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No memoryValue found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/memory-values", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Page<MemoryValueDto> readMemoryValues(Pageable pageable) {

        /* Getting memoryValue */
        return memoryValueService.findAll(pageable);
    }

    @ApiOperation(value = "Read al memoryValue size", notes = "An memoryValue is identified by its Id")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No memoryValue found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/memory-value/size", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Long readMemoryValueSize() {

        /* Getting memoryValue */
        return memoryValueService.count();
    }

    @ApiOperation(value = "Update a memoryValue", notes = "Change memoryValue description and/or permissions")
    @ApiResponses(value = {
        @ApiResponse(code = 204, message = "No content"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @PutMapping(value = "/memory-value/{memoryValueId}", consumes = "application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @F40gdaGatewayApi
    public ResponseEntity<MemoryValueDto> updateMemoryValue(
        @ApiParam(value = "MemoryValue identifier to update", required = true) @PathVariable("memoryValueId") Long memoryValueId,
        @Valid
        @ApiParam(value = "MemoryValue to update", required = true) @RequestBody MemoryValueDto memoryValue) {

        log.info("updateMemoryValue start - memoryValue: {}", memoryValue);

        /* Setting memoryValue ID */
        memoryValue.setId(memoryValueId);

        /* Updating memoryValue */
        Optional<MemoryValueDto> response = memoryValueService.partialUpdate(memoryValue);

        log.info("updateMemoryValue end ok - memoryValueId: {}", memoryValue.getId());

        return ResponseEntity.ok(response.orElse(null));
    }

    @ApiOperation(value = "Delete a memoryValue", notes = "Delete the memoryValue in the module and the IAM if no one use it")
    @ApiResponses(value = {
        @ApiResponse(code = 204, message = "MemoryValue is successfully deleted"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No memoryValue found for the given identifier"),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @DeleteMapping(value = "/memory-value/{memoryValueId}", produces = "application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @F40gdaGatewayApi
    public void deleteMemoryValue(
        @ApiParam(value = "MemoryValue identifier", required = true) @PathVariable(value = "memoryValueId") Long memoryValueId) {

        log.info("deleteMemoryValue start - memoryValueId: {}", memoryValueId);

        /* Deleting memoryValue */
        memoryValueService.delete(memoryValueId);

        log.info("deleteMemoryValue end ok - memoryValueId: {}", memoryValueId);
    }

    @ApiOperation(value = "Read all for autocomplete")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No broker found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/memory-value/autocomplete", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public List<ProjectionModel> readMemoryValueAutocomplete(@ApiParam(value = "creationDateStart" , required = false) @RequestParam(value = "creationDateStart", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime creationDateStart,
                                                             @ApiParam(value = "creationDateEnd" , required = false) @RequestParam(value = "creationDateEnd", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime creationDateEnd,
                                                             @ApiParam(value = "lastUpdateStart" , required = false) @RequestParam(value = "lastUpdateStart", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime lastUpdateStart,
                                                             @ApiParam(value = "lastUpdateEnd" , required = false) @RequestParam(value = "lastUpdateEnd", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime lastUpdateEnd,
                                                             @ApiParam(value = "memoryAddressCode" , required = false) @RequestParam(value = "memoryAddressCode", required = false) List<String> memoryAddressCode,
                                                             @ApiParam(value = "memoryAddressId" , required = false) @RequestParam(value = "memoryAddressId", required = false) List<String> memoryAddressId,
                                                             @ApiParam(value = "memoryAddressName" , required = false) @RequestParam(value = "memoryAddressName", required = false) List<String> memoryAddressName,
                                                             @ApiParam(value = "deviceId" , required = false) @RequestParam(value = "deviceId", required = false) Long deviceId
                                                                     ) {

        return memoryValueService.readMemoryValuesAutocomplete(creationDateStart, creationDateEnd, memoryAddressCode, memoryAddressId, memoryAddressName, deviceId);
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
    @GetMapping(value = "/memory-value/filter", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Page<MemoryValueDto> filterMemoryValue(@ApiParam(value = "valueStart" , required = false)@RequestParam(value = "valueStart", required = false) Double valueStart,
                                                      @ApiParam(value = "valueEnd" , required = false)@RequestParam(value = "valueEnd", required = false) Double valueEnd,
                                                      @ApiParam(value = "creationDateStart" , required = false) @RequestParam(value = "creationDateStart", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime creationDateStart,
                                                      @ApiParam(value = "creationDateEnd" , required = false) @RequestParam(value = "creationDateEnd", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime creationDateEnd,
                                                      @ApiParam(value = "lastUpdateStart" , required = false) @RequestParam(value = "lastUpdateStart", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime lastUpdateStart,
                                                      @ApiParam(value = "lastUpdateEnd" , required = false) @RequestParam(value = "lastUpdateEnd", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime lastUpdateEnd,
                                                      @ApiParam(value = "memoryAddressCode" , required = false) @RequestParam(value = "memoryAddressCode", required = false) List<String> memoryAddressCode,
                                                      @ApiParam(value = "memoryAddressId" , required = false) @RequestParam(value = "memoryAddressId", required = false) List<String> memoryAddressId,
                                                      @ApiParam(value = "memoryAddressName" , required = false) @RequestParam(value = "memoryAddressName", required = false) List<String> memoryAddressName,
                                                      @ApiParam(value = "deviceId" , required = false) @RequestParam(value = "deviceId", required = false) Long deviceId,
                                                      Pageable pageable) {

        /* Getting deviceList */
        return memoryValueService.readMemoryValueByFilters(valueStart, valueEnd, creationDateStart, creationDateEnd, lastUpdateStart, lastUpdateEnd, memoryAddressCode,memoryAddressId, memoryAddressName, deviceId, pageable);

    }
}




