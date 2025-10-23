package org.example;

import com.sun.jna.ptr.IntByReference;
import io.github.libsdl4j.api.event.SDL_Event;
import io.github.libsdl4j.api.keycode.SDL_Keycode;
import io.github.libsdl4j.api.rect.SDL_Rect;
import io.github.libsdl4j.api.render.SDL_Renderer;
import io.github.libsdl4j.api.video.SDL_Window;

import java.util.ArrayList;
import java.util.List;

import static io.github.libsdl4j.api.Sdl.SDL_Init;
import static io.github.libsdl4j.api.Sdl.SDL_Quit;
import static io.github.libsdl4j.api.SdlSubSystemConst.SDL_INIT_EVERYTHING;
import static io.github.libsdl4j.api.error.SdlError.SDL_GetError;
import static io.github.libsdl4j.api.event.SDL_EventType.*;
import static io.github.libsdl4j.api.event.SdlEvents.SDL_PollEvent;
import static io.github.libsdl4j.api.mouse.SDL_Button.SDL_BUTTON_LEFT;
import static io.github.libsdl4j.api.mouse.SdlMouse.SDL_GetMouseState;
import static io.github.libsdl4j.api.render.SDL_RendererFlags.SDL_RENDERER_ACCELERATED;
import static io.github.libsdl4j.api.render.SdlRender.*;
import static io.github.libsdl4j.api.video.SDL_WindowFlags.*;
import static io.github.libsdl4j.api.video.SdlVideo.SDL_CreateWindow;
import static io.github.libsdl4j.api.video.SdlVideoConst.SDL_WINDOWPOS_CENTERED;

public class Main {

    public static void main(String[] args) {
        int windowWidth = 600;
        int windowHeight = 300;
        int boxWidth = windowWidth / 3;
        int boxWidthPadding = boxWidth / 10; //bosluk
        int boxHeight = windowHeight / 3;
        int boxHeightPadding = boxHeight / 10; //bosluk
        boolean ok = false;
        List <MatrixFullEmpty> line1= new ArrayList<>(List.of(MatrixFullEmpty.EMPTY,MatrixFullEmpty.EMPTY,MatrixFullEmpty.EMPTY));
        List <MatrixFullEmpty> line2 = new ArrayList<>(List.of(MatrixFullEmpty.EMPTY, MatrixFullEmpty.EMPTY, MatrixFullEmpty.EMPTY));
        List <MatrixFullEmpty> line3 = new ArrayList<>(List.of(MatrixFullEmpty.EMPTY, MatrixFullEmpty.EMPTY, MatrixFullEmpty.EMPTY));
        List <List <MatrixFullEmpty>> table = new ArrayList<>(List.of(line1, line2, line3));

        // Initialize SDL
        int result = SDL_Init(SDL_INIT_EVERYTHING);
        if (result != 0) {
            throw new IllegalStateException("Unable to initialize SDL library (Error code " + result + "): " + SDL_GetError());
        }

        // Create and init the window
        SDL_Window window = SDL_CreateWindow("XO GAME", SDL_WINDOWPOS_CENTERED, SDL_WINDOWPOS_CENTERED, windowWidth, windowHeight, SDL_WINDOW_SHOWN);

        if (window == null) {
            throw new IllegalStateException("Unable to create SDL window: " + SDL_GetError());
        }

        // Create and init the renderer
        SDL_Renderer renderer = SDL_CreateRenderer(window, -1, SDL_RENDERER_ACCELERATED);
        if (renderer == null) {
            throw new IllegalStateException("Unable to create SDL renderer: " + SDL_GetError());
        }

        // Set color of renderer to green
        SDL_SetRenderDrawColor(renderer, (byte) 15, (byte) 106, (byte) 247, (byte) 255);


        // Clear the window and make it all red
        SDL_RenderClear(renderer);

        SDL_SetRenderDrawColor(renderer, (byte) 255, (byte) 255, (byte) 255, (byte) 255);

        SDL_RenderDrawLine(renderer, boxWidth, 0, boxWidth, windowHeight);
        SDL_RenderDrawLine(renderer, boxWidth * 2, 0, boxWidth * 2, windowHeight);
        SDL_RenderDrawLine(renderer, 0,boxHeight, windowWidth, boxHeight);
        SDL_RenderDrawLine(renderer, 0, boxHeight * 2, windowWidth, boxHeight * 2);

        // Render the changes above ( which up until now had just happened behind the scenes )
        SDL_RenderPresent(renderer);

        // Start an event loop and react to events
        SDL_Event evt = new SDL_Event();
        boolean shouldRun = true;
        while (shouldRun) {
            while (SDL_PollEvent(evt) != 0) {
                switch (evt.type) {
                    case SDL_MOUSEBUTTONDOWN:
                        if(evt.button.button == SDL_BUTTON_LEFT){

                            IntByReference x = new IntByReference();
                            IntByReference y = new IntByReference();
                            SDL_GetMouseState(x, y);

                            int Xbox = x.getValue() / boxWidth;
                            int Ybox = y.getValue() / boxHeight;

                            if (table.get(Ybox).get(Xbox) != MatrixFullEmpty.EMPTY) {
                                break;
                            }

                            if(!ok) {
                                //sol-sag
                                int x10 = Xbox * boxWidth;
                                int y10 = Ybox * boxHeight;
                                int x20 = x10 + boxWidth;
                                int y20 = y10 + boxHeight;

                                //sag-sol
                                int x11 = x10 + boxWidth;
                                int y11 = y10;
                                int x21 = x20 - boxWidth;
                                int y21 = y20;

                                //draw X
                                SDL_RenderDrawLine(renderer, x10, y10, x20, y20);
                                SDL_RenderDrawLine(renderer, x11, y11, x21, y21);
                                SDL_RenderPresent(renderer);

                                List<MatrixFullEmpty> line  = table.get(Ybox);
                                line.set(Xbox, MatrixFullEmpty.X);
                                table.set(Ybox, line);
                                ok = true;

                                    if(line1.get(0) != MatrixFullEmpty.EMPTY && line1.get(0) == line1.get(1) && line1.get(0) == line1.get(2)){
                                        if(line1.get(0) == MatrixFullEmpty.X){
                                            System.out.println("X won");
                                        }
                                        if(line1.get(0) == MatrixFullEmpty.SQUARE){
                                            System.out.println("O won");
                                        }
                                        shouldRun = false;
                                    }
                                    if(line1.get(0) != MatrixFullEmpty.EMPTY && line1.get(0) == line2.get(0) && line1.get(0) == line3.get(0)){
                                        if(line1.get(0) == MatrixFullEmpty.X){
                                            System.out.println("X won");
                                        }
                                        if(line1.get(0) == MatrixFullEmpty.SQUARE){
                                            System.out.println("O won");
                                        }
                                        shouldRun = false;
                                    }
                                    if(line1.get(0) != MatrixFullEmpty.EMPTY && line1.get(0) == line2.get(1) && line1.get(0) == line3.get(2)){
                                        if(line1.get(0) == MatrixFullEmpty.X){
                                            System.out.println("X won");
                                        }
                                        if(line1.get(0) == MatrixFullEmpty.SQUARE){
                                            System.out.println("O won");
                                        }
                                        shouldRun = false;
                                    }
                                    if(line1.get(1) != MatrixFullEmpty.EMPTY && line1.get(1) == line2.get(1) && line1.get(1) == line3.get(1)){
                                        if(line1.get(1) == MatrixFullEmpty.X){
                                            System.out.println("X won");
                                        }
                                        if(line1.get(1) == MatrixFullEmpty.SQUARE){
                                            System.out.println("O won");
                                        }
                                        shouldRun = false;
                                    }
                                    if(line1.get(2) != MatrixFullEmpty.EMPTY && line1.get(2) == line2.get(1) && line1.get(2) == line3.get(0)){
                                        if(line1.get(2) == MatrixFullEmpty.X){
                                            System.out.println("X won");
                                        }
                                        if(line1.get(2) == MatrixFullEmpty.SQUARE){
                                            System.out.println("O won");
                                        }
                                        shouldRun = false;
                                    }
                                    if(line1.get(2) != MatrixFullEmpty.EMPTY && line1.get(2) == line2.get(2) && line1.get(2) == line3.get(2)){
                                        if(line1.get(2) == MatrixFullEmpty.X){
                                            System.out.println("X won");
                                        }
                                        if(line1.get(2) == MatrixFullEmpty.SQUARE){
                                            System.out.println("O won");
                                        }
                                        shouldRun = false;
                                    }

                                    if(line2.get(0) != MatrixFullEmpty.EMPTY && line2.get(0) == line2.get(1) && line2.get(0) == line2.get(2)){
                                        if(line2.get(0) == MatrixFullEmpty.X){
                                            System.out.println("X won");
                                        }
                                        if(line2.get(0) == MatrixFullEmpty.SQUARE){
                                            System.out.println("O won");
                                        }
                                        shouldRun = false;
                                    }

                                    if(line3.get(0) != MatrixFullEmpty.EMPTY && line3.get(0) == line3.get(1) && line3.get(0) == line3.get(2)){
                                        if(line3.get(0) == MatrixFullEmpty.X){
                                            System.out.println("X won");
                                        }
                                        if(line3.get(0) == MatrixFullEmpty.SQUARE){
                                            System.out.println("O won");
                                        }
                                        shouldRun = false;
                                    }

                            }else{
                                SDL_Rect rect = new SDL_Rect();
                                rect.x = Xbox * boxWidth + boxWidthPadding;
                                rect.y = Ybox * boxHeight + boxHeightPadding;
                                rect.h = boxHeight - boxHeightPadding * 2;
                                rect.w = boxWidth - boxWidthPadding * 2;

                                SDL_RenderDrawRect(renderer, rect);
                                SDL_RenderPresent(renderer);
                                List<MatrixFullEmpty> line  = table.get(Ybox);
                                line.set(Xbox, MatrixFullEmpty.SQUARE);
                                table.set(Ybox, line);
                                ok = false;
                            }
                        }
                        break;
                    case SDL_QUIT:
                        shouldRun = false;
                        break;
                    case SDL_KEYDOWN:
                        if (evt.button.button == SDL_BUTTON_LEFT) {
                            IntByReference x = new IntByReference();
                            IntByReference y = new IntByReference();
                            SDL_GetMouseState(x, y);
                            System.out.println("coordinate x: " + x.getValue() + "\ncoordiante y: " + y.getValue());

                            if(evt.key.keysym.sym == SDL_Keycode.SDLK_X){

                            }
                        }
                        if(evt.key.keysym.sym == SDL_Keycode.SDLK_0){
                            System.out.println("0 PRESSED");
                        }
                        break;
                    default:
                        break;
                }
            }
        }
        SDL_Quit();
    }
}