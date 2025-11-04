

<template>
  <div class="ai-review">

    <h1>AI Oops&oops 품평 시스템</h1>
    <textarea v-model="userInput" placeholder="글을 작성하세요"></textarea>
    <div class="btn-group">
      <button @click="sendReview">AI 품평 받기</button>
      <button @click="analyzeKeywords">감정 키워드 분석하기</button>
    </div>


    <div v-if="loading"> AI가 품평 중입니다...</div>
    <div v-if="result" class="result">
      <h3>AI 품평 결과</h3>
      <p>{{ result }}</p>
    </div>

    <div v-if="keywords.length" class="keyword-result">
      <h3>감정 키워드 분석 결과</h3>
      <div class="keyword-list">
        <span v-for="(k, i) in keywords" :key="i" class="keyword">{{ k }}</span>
      </div>
    </div>

  </div>
</template>

<script setup>
import {ref} from 'vue'
import axios from 'axios'

const userInput = ref('')
const result = ref('')
const keywords = ref([])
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

const analyzeKeywords = async () => {
  if (!userInput.value.trim()) {
    alert('글을 입력하세요!')
    return
  }
  loading.value = true
  result.value = ''
  keywords.value = []

  try {
    const res = await axios.post('http://localhost:8080/api/analyze', {
      content: userInput.value
    })
    // LLM 응답이 문자열(JSON 형태)일 수 있으므로 파싱 시도
    let data = res.data
    if (typeof data === 'string') {
      try {
        data = JSON.parse(data)
      } catch (e) {
        console.warn('응답이 순수 JSON 문자열이 아님:', data)
      }
    }

    if (data.keywords) {
      keywords.value = data.keywords
    } else {
      // 혹시 content 내부에 JSON 문자열로 들어올 경우
      if (data.result && typeof data.result === 'string' && data.result.includes('keywords')) {
        const parsed = JSON.parse(data.result)
        keywords.value = parsed.keywords || []
      } else {
        keywords.value = ['결과를 해석할 수 없습니다.']
      }
    }
  } catch (err) {
    console.error(err)
    keywords.value = ['감정 키워드 분석 중 오류가 발생했습니다.']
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
.btn-group {
  display: flex;
  justify-content: center;
  gap: 10px;
}
button {
  padding: 10px 20px;
  font-size: 16px;
}
.result, .keyword-result {
  margin-top: 20px;
  background: #f4f4f4;
  padding: 20px;
  border-radius: 10px;
}
.keyword-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
}
.keyword {
  background: #dbeafe;
  color: #1e3a8a;
  padding: 5px 10px;
  border-radius: 6px;
  font-weight: 600;
}
</style>
