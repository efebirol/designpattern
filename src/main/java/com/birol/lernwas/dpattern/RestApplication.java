package com.birol.lernwas.dpattern;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/** Einstiegspunkt der REST-API: alle Resources liegen unter /api. */
@ApplicationPath("/api")
public class RestApplication extends Application {
}
