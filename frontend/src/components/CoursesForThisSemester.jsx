const courses = [
  { name: 'Web Technology', hours: '18:00–21:00', group: 'A' },
  { name: 'Software Engineering', hours: '13:00–16:00', group: 'B' },
  { name: 'Data Structure', hours: '18:00–21:00', group: 'C' },
]

export default function CoursesForThisSemester() {
  return (
    <ul>
      {courses.map(course => (
        <li key={course.name}>
          {course.name} (Group {course.group}, {course.hours})
        </li>
      ))}
    </ul>
  )
}
