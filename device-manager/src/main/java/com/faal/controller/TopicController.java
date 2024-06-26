package com.faal.controller;

import com.faal.annotations.F40gdaGatewayApi;
import com.faal.exceptions.BadRequestHttpException;
import com.faal.model.AggregationAutoComplete;
import com.faal.model.BrokerDto;
import com.faal.model.TopicDto;
import com.faal.services.TopicService;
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
public class TopicController {

    @Autowired
    private TopicService topicService;

    @ApiOperation(value = "Create topic", notes = "An topic is ")
    @ApiResponses(value = {
        @ApiResponse(code = 201, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 500, message = "Internal server error during request processing")
    })
    @PostMapping(value = "/topic", consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity createTopic(
        @ApiParam(value = "Topic to create", required = true) @Valid @RequestBody TopicDto topic) {

        if (topic.getId() != null){
            return updateTopic(topic.getId(), topic);
        }
        log.info("request to create Topic {}", topic);

        try{
            topic = topicService.save(topic);
        }catch (BadRequestHttpException e){
            log.error("creating topic {}, error {}", topic, e.getMessage());
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }


        log.info("created Topic {}", topic);

        return ResponseEntity.of(Optional.of(topic));

    }

    @ApiOperation(value = "Read a topic by its Id", notes = "A topic is identified by its Id")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No topic found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/topic/{topicId}", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Optional<TopicDto> readTopicById(
        @ApiParam(value = "Name of the topic", required = true) @PathVariable(value = "topicId") Long topicId) {

        /* Getting topic */
        Optional<TopicDto> topic = topicService.findOne(topicId);

        log.info("[readTopicById]");
        return topic;
    }

    @ApiOperation(value = "Read al topics", notes = "A topic is identified by its Id")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No topic found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/topic", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Page<TopicDto> readTopics(Pageable pageable) {

        /* Getting topic */
        return topicService.findAll(pageable);
    }

    @ApiOperation(value = "Read al topic size", notes = "An topic is identified by its Id")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No topic found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/topic/size", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Long readTopicSize() {

        /* Getting topic */
        return topicService.count();
    }

    @ApiOperation(value = "Update a topic", notes = "Change topic description and/or permissions")
    @ApiResponses(value = {
        @ApiResponse(code = 204, message = "No content"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @PutMapping(value = "/topic/{topicId}", consumes = "application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @F40gdaGatewayApi
    public ResponseEntity<TopicDto> updateTopic(
        @ApiParam(value = "Topic identifier to update", required = true) @PathVariable("topicId") Long topicId,
        @Valid
        @ApiParam(value = "Topic to update", required = true) @RequestBody TopicDto topic) {

        log.info("updateTopic start - topic: {}", topic);

        /* Setting topic ID */
        topic.setId(topicId);

        /* Updating topic */
        Optional<TopicDto> response = topicService.partialUpdate(topic);

        log.info("updateTopic end ok - topicId: {}", topic.getId());

        return ResponseEntity.ok(response.orElse(null));
    }

    @ApiOperation(value = "Delete a topic", notes = "Delete the topic in the module and the IAM if no one use it")
    @ApiResponses(value = {
        @ApiResponse(code = 204, message = "Topic is successfully deleted"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No topic found for the given identifier"),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @DeleteMapping(value = "/topic/{topicId}", produces = "application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @F40gdaGatewayApi
    public void deleteTopic(
        @ApiParam(value = "Topic identifier", required = true) @PathVariable(value = "topicId") Long topicId) {

        log.info("deleteTopic start - topicId: {}", topicId);

        /* Deleting topic */
        topicService.delete(topicId);

        log.info("deleteTopic end ok - topicId: {}", topicId);
    }

    @ApiOperation(value = "Read all for autocomplete")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success"),
        @ApiResponse(code = 400, message = "Request sent by the client was syntactically incorrect"),
        @ApiResponse(code = 404, message = "No broker found for the given name."),
        @ApiResponse(code = 500, message = "Internal server error during request processing")})
    @GetMapping(value = "/topic/autocomplete", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public List<AggregationAutoComplete> readTopicAutocomplete() {

        return topicService.readTopicsAutocomplete();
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
    @GetMapping(value = "/topic/filter", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @F40gdaGatewayApi
    public Page<TopicDto> filterTopicsFilter(@ApiParam(value = "name" , required = false)@RequestParam(value = "name", required = false) String name,
                                         @ApiParam(value = "creationDateStart" , required = false) @RequestParam(value = "creationDateStart", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime creationDateStart,
                                         @ApiParam(value = "creationDateEnd" , required = false) @RequestParam(value = "creationDateEnd", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime creationDateEnd,
                                         @ApiParam(value = "lastUpdateStart" , required = false) @RequestParam(value = "lastUpdateStart", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime lastUpdateStart,
                                         @ApiParam(value = "lastUpdateEnd" , required = false) @RequestParam(value = "lastUpdateEnd", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime lastUpdateEnd,
                                         @ApiParam(value = "brokers" , required = false) @RequestParam(value = "brokers", required = false) List<Long>  brokers,
                                         Pageable pageable) {

        log.info("[TopicController][filterTopicsFilter] filter on topics");
        /* Getting deviceList */
        return topicService.readTopicsByFilters(name, creationDateStart, creationDateEnd, lastUpdateStart, lastUpdateEnd, brokers, pageable);

    }
}




