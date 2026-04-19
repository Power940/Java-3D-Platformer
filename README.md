# Java 3D Platformer
simple Java 3D platformer made using java swing

<h2>I do not plan on working on this project anymore</h2>

<h1>Key Binds</h1>

w - forward<br>
a - left<br>
s - down<br>
d - right<br>
space bar - jump<br>
j - fly mode toggle<br>
left arrow - previous level<br>
right arrow - next level<br>
move mouse - look around<br>

<h1>How it works</h1>

(look at src/Managers/GameManager for changing sensitivity and different constants)

It reads in text files in the levels folder and creates an array of blocks inside of a level object. when a block is created or moved it creates an array of triagles made up of 3 points in 3d space and a normal. then whenever the game needs to render a frame it grabs the current location of the camera, the direction it's facing, and an array of all the triangles from all blocks in the current level. It then removes triangles if one of it's normal isn't facing the carmeras facing direction, or if it's behind the camera. converts all of the 3d triagnles into 2d triangles. Then it sorts all of those triagnles based on how far away they are from the camera. Finnally it sends all of that 2d triagnle data to swing and draws that to the screen using graphics2D. the collision is pretty basic since everything is a cube.
