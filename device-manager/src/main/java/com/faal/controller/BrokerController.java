package com.faal.controller;

import com.faal.annotations.F40gdaGatewayApi;
import com.faal.enumerate.DeviceStatus;
import com.faal.exceptions.BadRequestHttpException;
import com.faal.model.AggregationAutoComplete;
import com.faal.model.BrokerDto;
import com.faal.model.DeviceDto;
import com.faal.services.BrokerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.misc.Interval;
import org.postgresql.util.PGInterval;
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
public class BrokerController {

    @Autowired
    private BrokerService brokerService;

    @ApiOperation(value = "Create broker", notes = "An broker is ")
    @ApiResponses(value = {
        @ApiResponse(code = 201, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 500, message = "Internal server error during request processing")
    })
    @PostMapping(value = "/broker", consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity createBroker(
        @ApiParam(value = "Broker to create", required = true) @Valid @RequestBody BrokerDto broker) {



        if (broker.getId() != null){
            return updateBroker(broker.getId(), broker);
        }
        try{
            log.info("request to create broker {}", broker);
            broker = brokerService.save(broker);
        }catch (BadRequestHttpException e){
            log.error("creating broker {}, error {}", broker, e.getMessage());
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }


        log.info("created Broker {}", broker);

        return ResponseEntity.of(Optional.of(broker));

    }

    @ApiOperation(value = "Read a broker by its Id", notes = "A broker is identified by its Id")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No broker found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/broker/{brokerId}", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Optional<BrokerDto> readBrokerById(
        @ApiParam(value = "Name of the broker", required = true) @PathVariable(value = "brokerId") Long brokerId) {

        log.info("[readBrokerById] id {}", brokerId);

        /* Getting broker */
        Optional<BrokerDto> broker = brokerService.findOne(brokerId);

        log.info("[readBrokerById] broker {}", broker);
        return broker;
    }

    @ApiOperation(value = "Read al brokers", notes = "A broker is identified by its Id")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No broker found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/brokers", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Page<BrokerDto> readBrokers(Pageable pageable) {

        /* Getting broker */
        return brokerService.findAll(pageable);
    }

    @ApiOperation(value = "Read al broker size", notes = "An broker is identified by its Id")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No broker found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/broker/size", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Long readBrokerSize() {

        /* Getting broker */
        return brokerService.count();
    }

    @ApiOperation(value = "Update a broker", notes = "Change broker description and/or permissions")
    @ApiResponses(value = {
        @ApiResponse(code = 204, message = "No content"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @PutMapping(value = "/broker/{brokerId}", consumes = "application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @F40gdaGatewayApi
    public ResponseEntity<BrokerDto> updateBroker(
        @ApiParam(value = "Broker identifier to update", required = true) @PathVariable("brokerId") Long brokerId,
        @Valid
        @ApiParam(value = "Broker to update", required = true) @RequestBody BrokerDto broker) {

        log.info("updateBroker start - broker: {}", broker);

        /* Setting broker ID */
        broker.setId(brokerId);

        /* Updating broker */
        Optional<BrokerDto> response = brokerService.partialUpdate(broker);

        log.info("updateBroker end ok - broker: {}", response);

        return ResponseEntity.ok(response.orElse(null));
    }

    @ApiOperation(value = "Delete a broker", notes = "Delete the broker in the module and the IAM if no one use it")
    @ApiResponses(value = {
        @ApiResponse(code = 204, message = "Broker is successfully deleted"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No broker found for the given identifier"),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @DeleteMapping(value = "/broker/{brokerId}", produces = "application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @F40gdaGatewayApi
    public void deleteBroker(
        @ApiParam(value = "Broker identifier", required = true) @PathVariable(value = "brokerId") Long brokerId) {

        log.info("deleteBroker start - brokerId: {}", brokerId);

        /* Deleting broker */
        brokerService.delete(brokerId);

        log.info("deleteBroker end ok - brokerId: {}", brokerId);

    }

    @ApiOperation(value = "Read all for autocomplete")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No broker found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/broker/autocomplete", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public List<AggregationAutoComplete> readBrokerAutocomplete(Pageable pageable) {

        return brokerService.readBrokersAutocomplete();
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
    @GetMapping(value = "/broker/filter", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Page<BrokerDto> filterDevices(@ApiParam(value = "code" , required = false)@RequestParam(value = "code", required = false) String code,
                                         @ApiParam(value = "name" , required = false)@RequestParam(value = "name", required = false) String name,
                                         @ApiParam(value = "creationDateStart" , required = false) @RequestParam(value = "creationDateStart", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime creationDateStart,
                                         @ApiParam(value = "creationDateEnd" , required = false) @RequestParam(value = "creationDateEnd", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime creationDateEnd,
                                         @ApiParam(value = "lastUpdateStart" , required = false) @RequestParam(value = "lastUpdateStart", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime lastUpdateStart,
                                         @ApiParam(value = "lastUpdateEnd" , required = false) @RequestParam(value = "lastUpdateEnd", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime lastUpdateEnd,
                                         @ApiParam(value = "topics" , required = false) @RequestParam(value = "topics", required = false) List<String>  topics,
                                         Pageable pageable) {

        /* Getting deviceList */
        return brokerService.readBrokersByFilters(name, code, creationDateStart, creationDateEnd, lastUpdateStart, lastUpdateEnd, topics, pageable);

    }
}




