<template>
        <div class="login">

        
          <form action class="form" @submit.prevent="contact">
            <h2 class="title text-4xl font-bold mb-4 text-blue-500">Contacto</h2>
            <label class="form-label" for="#name">Name:</label>
            <input
              v-model="name"
              class="form-input"
              type="text"
              id="name"
              required
              placeholder="Name"
            >

            <label class="form-label" for="#email">Email:</label>
            <input
              v-model="email"
              class="form-input"
              type="email"
              id="email"
              required
              placeholder="Email"
            >

            <label class="form-label" for="#message">Message:</label>
            <textarea class="form-message-input" v-model="message" placeholder="Message"></textarea>

            <p v-if="error" class="error">You have entered the wrong email or password.</p>
            <input class="form-submit" type="submit" value="Send">
          </form>
        </div>

</template>


<style lang="scss" scoped>
.login {
  padding: 2rem;
}
.title {
  text-align: center;
}
.form {
  margin: 3rem auto;
  display: flex;
  flex-direction: column;
  justify-content: center;
  width: 20%;
  min-width: 650px;
  max-width: 100%;
  background: rgba(10, 25, 37, 0.9);
  border-radius: 5px;
  padding: 40px;
  box-shadow: 0 4px 10px 4px rgba(0, 0, 0, 0.3);
}
.form-label {
  margin-top: 2rem;
  color: white;
  margin-bottom: 0.5rem;
  &:first-of-type {
    margin-top: 0rem;
  }
}
.form-input {
  padding: 10px 15px;
  background: none;
  background-image: none;
  border: 1px solid white;
  color: white;
  &:focus {
    outline: 0;
    border-color: #1ab188;
  }
}
.form-message-input {
  padding: 10px 15px;
  height: 100px;
  background: none;
  background-image: none;
  border: 1px solid white;
  color: white;
  &:focus {
    outline: 0;
    border-color: #1ab188;
  }
}
.form-submit {
  background: #3c55a7;
  border: none;
  color: white;
  margin-top: 3rem;
  padding: 1rem 0;
  cursor: pointer;
  transition: background 0.2s;
  &:hover {
    background: #0b9185;
  }
}
  .form-register {
  //background: #6c55a8;
  border: none;
  color: blue;
  margin-top: 3rem;
  padding: 1rem 0;
  cursor: pointer;
  transition: background 0.2s;
  &:hover {
    color: red;
  }
}
.error {
  margin: 1rem 0 0;
  color: #ff4a96;
}
.msg {
  margin-top: 3rem;
  text-align: center;
}
.form-page {
  /* Imagen de fondo */
  background-image: url('@/assets/fondo.jpg');
  background-size: cover;       /* Que ocupe todo */
  background-position: center;  /* Centrado */
  background-repeat: no-repeat;

  /* Para que ocupe todo el alto disponible */
  min-height: calc(100vh - var(--alto-menu) - var(--alto-footer));
  display: flex;
  align-items: center; /* Centra el formulario verticalmente */
  justify-content: center;
}
.form-container {
  background-color: rgba(255, 255, 255, 0.8); /* Opcional: capa semitransparente */
  padding: 2rem;
  border-radius: 8px;
}
</style>
