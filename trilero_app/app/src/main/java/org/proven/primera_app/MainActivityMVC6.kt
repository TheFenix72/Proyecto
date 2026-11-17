package org.proven.primera_app

/** Pantalla de 6 cubos */
class MainActivityMVC6 : BaseGameActivity() {
    override val layoutRes = R.layout.trilero_layout6
    override val cubeIds = intArrayOf(
        R.id.ivCube1, R.id.ivCube2, R.id.ivCube3,
        R.id.ivCube4, R.id.ivCube5, R.id.ivCube6
    )
    override val otherActivity = MainActivityMVC::class.java
    override val switchText = "Jugar con 3 cubos"
}
