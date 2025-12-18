package com.example.InvestCS.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;


public class SteamApiResponse {
    
    @JsonProperty("response")
    private Response response;
    
    public Response getResponse() {
        return response;
    }
    
    public void setResponse(Response response) {
        this.response = response;
    }
    
    public static class Response {
        @JsonProperty("players")
        private List<SteamUserDto> players;
        
        public List<SteamUserDto> getPlayers() {
            return players;
        }
        
        public void setPlayers(List<SteamUserDto> players) {
            this.players = players;
        }
    }
}

