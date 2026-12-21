cmake_minimum_required(VERSION 3.21)
# projectM's version.h is filled from CMAKE_PROJECT_VERSION_*, i.e. the top-level project, which is
# this one; it must therefore carry projectM's own version or those macros come out empty.
project(goonjvis VERSION 4.1.8 LANGUAGES C CXX)

# projectM, built from the vendored release source. Shared, so libprojectM-4.so ships as its own
# replaceable library (LGPL-2.1); no playlist library, tests, docs or SDL test UI.
set(BUILD_SHARED_LIBS ON CACHE BOOL "" FORCE)
set(ENABLE_PLAYLIST OFF CACHE BOOL "" FORCE)
set(ENABLE_SDL_UI OFF CACHE BOOL "" FORCE)
set(ENABLE_SYSTEM_PROJECTM_EVAL OFF CACHE BOOL "" FORCE)
set(ENABLE_SYSTEM_GLM OFF CACHE BOOL "" FORCE)
set(BUILD_TESTING OFF CACHE BOOL "" FORCE)
set(BUILD_DOCS OFF CACHE BOOL "" FORCE)
set(ENABLE_INSTALL OFF CACHE BOOL "" FORCE)
# Strip at link time: the app's own strip step cannot find this NDK, and unstripped projectM is ~15 MB.
set(CMAKE_SHARED_LINKER_FLAGS "${CMAKE_SHARED_LINKER_FLAGS} -s")
add_subdirectory(projectm)

add_library(goonjvis SHARED goonjvis.cpp)
target_link_libraries(goonjvis PRIVATE libprojectM::projectM GLESv3 log)
