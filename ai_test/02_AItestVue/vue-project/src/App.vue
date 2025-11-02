

<template>
  <div class="ai-review">
    <h1>AI 품평 시스템</h1>
    <textarea v-model="userInput" placeholder="글을 작성하세요"></textarea>
    <button @click="sendReview">AI 품평 받기</button>

    <div v-if="loading"> AI가 품평 중입니다...</div>
    <div v-if="result" class="result">
      <h3>AI 품평 결과</h3>
      <p>{{ result }}</p>
    </div>
  </div>
</template>

<script setup>
import {ref} from 'vue'
import axios from 'axios'

const userInput = ref('')
const result = ref('')
const loading = ref(false)

const sendReview = async () => {
  if (!userInput.value.trim()) {
    alert('글을 입력하세요!')
    return
  }
  loading.value = true
  result.value = ''

  try {
    const res = await axios.post('http://localhost:8080/api/review', {
      content: userInput.value
    })
    result.value = res.data.result
  } catch (err) {
    console.error(err)
    result.value = 'AI 품평 중 오류가 발생했습니다.'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.ai-review {
  max-width: 600px;
  margin: 50px auto;
  text-align: center;
}
textarea {
  width: 100%;
  height: 150px;
  margin-bottom: 20px;
  padding: 10px;
  font-size: 16px;
}
button {
  padding: 10px 20px;
  font-size: 16px;
}
.result {
  margin-top: 20px;
  background: #f4f4f4;
  padding: 20px;
  border-radius: 10px;
}
</style>
