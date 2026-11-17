package org.proven.primera_app

/** Pantalla de 3 cubos */
class MainActivityMVC : BaseGameActivity() {
    override val layoutRes = R.layout.trilero_layout
    override val cubeIds = intArrayOf(R.id.ivCube1, R.id.ivCube2, R.id.ivCube3)
    override val otherActivity = MainActivityMVC6::class.java
    override val switchText = "Jugar con 6 cubos"
}
