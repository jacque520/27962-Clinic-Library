import '../App.css'

function HomePage() {

const gender = 'F';

const books = [
        {
code:"Web001",
name:"Full stack web technology",
author:"Shema",
price: 200
        },
        {
code: "SOD001",
name: "Mastering Software engineering",
author:'Ines',
price: 190
        },
        {
code: "FIN001",
name: "Foundation of Finance",
author: 'Eric',
price: 150
        }
    ]

const courses = [
        {
            code: "INSY188",
            name: "Web Technology and Internet",
            time: "18:00 - 21:00"
        },
        {
            code: "INSY189",
            name: "Software Testing",
            time: "13:00 - 16:00"
        } ,
        {
            code: "INSY190",
            name: "Fountation of finance",
            time: "08:00 - 11:00"
        }
    ]

const totalPrice = books.reduce((sum, book) => sum + book.price, 0)

return (
<div>
<div><h2>This is the home page</h2></div>
<div><p>These are the available books :<br/></p></div>
<div>{
gender === 'F' ? <div>hello Girl</div> : <div>hello Boy</div>
}</div>

<h3>All Courses</h3>
<table className="course-table">
<thead>
<tr>
<th>Code</th>
<th>Course Name</th>
<th>Time</th>
</tr>
</thead>
<tbody>
{
courses.map(course => (
<tr key={course.code}>
<td>{course.code}</td>
<td>{course.name}</td>
<td>{course.time}</td>
</tr>
))
}
</tbody>
</table>

<p>This is the available books:</p>
<div>
<ol>
{
books.map(book => <li key={book.code}>This is the name of {book.name}, its author is {book.author} , and its price is {book.price}</li>)
}
</ol>
<p>The total Price for this {books.length} books is {totalPrice}.</p>
</div>
</div>
  )
}

export default HomePage
