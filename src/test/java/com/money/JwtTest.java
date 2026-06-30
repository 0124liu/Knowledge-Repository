package com.money;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class JwtTest {


    @Test
    public void testGenerateJwt() {

        Map<String, Object> claims = new HashMap<>();
        claims.put("id", "123456");
        claims.put("username", "admin");


        String jwt = Jwts.builder().signWith(SignatureAlgorithm.HS256, "aXRoZWltYQ==")
                .addClaims(claims)
                        .setExpiration(new Date(System.currentTimeMillis() + 3600*1000))
                                .compact();

        System.out.println(jwt);
    }

    @Test
    public void testParseJwt(){
        Map<String, Object> claimsMap = new HashMap<>();
        claimsMap.put("id", "123456");
        claimsMap.put("username", "admin");
        String jwt = Jwts.builder().signWith(SignatureAlgorithm.HS256, "aXRoZWltYQ==")
                .addClaims(claimsMap)
                .setExpiration(new Date(System.currentTimeMillis() + 3600 * 1000))
                .compact();

        Claims claims = Jwts.parser().setSigningKey("aXRoZWltYQ==")
                .parseClaimsJws(jwt)
                .getBody();

        System.out.println( claims);
    }
}
